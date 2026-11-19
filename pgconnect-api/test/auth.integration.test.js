const test = require('node:test');
const assert = require('node:assert/strict');
const mongoose = require('mongoose');
const { MongoMemoryServer } = require('mongodb-memory-server');
const request = require('supertest');

process.env.NODE_ENV = 'test';
process.env.CORS_ORIGIN = 'http://localhost:3000';
process.env.OTP_DELIVERY_MODE = 'provider';
process.env.JWT_ACCESS_SECRET = 'integration-access-secret-0123456789-abcdef';
process.env.JWT_REFRESH_SECRET = 'integration-refresh-secret-0123456789-abcdef';
process.env.OTP_HASH_SECRET = 'integration-otp-hash-secret-0123456789-abcdef';

const app = require('../src/app');
const User = require('../src/models/user.model');

let mongo;

test.before(async () => {
  mongo = await MongoMemoryServer.create({ instance: { launchTimeout: 30_000 } });
  await mongoose.connect(mongo.getUri());
});

test('health and readiness report connected state once MongoDB is available', async () => {
  const health = await request(app).get('/health').expect(200);
  assert.deepEqual(health.body, { status: 'ok', db: 'connected' });

  const ready = await request(app).get('/ready').expect(200);
  assert.deepEqual(ready.body, { status: 'ready', db: 'connected' });
});

test.after(async () => {
  await mongoose.disconnect();
  await mongo?.stop();
});

test('registration returns equivalent responses for existing and new contacts when delivery is unavailable', async () => {
  await User.create({ fullName: 'Existing Resident', email: 'existing@example.test', isVerified: true });
  const existing = await request(app).post('/auth/register').send({
    fullName: 'Different Name', email: 'existing@example.test',
  });
  const fresh = await request(app).post('/auth/register').send({
    fullName: 'New Resident', email: 'fresh@example.test',
  });

  assert.equal(existing.status, 202);
  assert.equal(fresh.status, 202);
  assert.deepEqual(existing.body, fresh.body);
  assert.equal(await User.countDocuments({ email: 'fresh@example.test' }), 1);
});

test('login-code request returns equivalent responses for known and unknown contacts', async () => {
  await User.create({ fullName: 'Known Resident', email: 'known@example.test', isVerified: true });
  const known = await request(app).post('/auth/login').send({ email: 'known@example.test' });
  const unknown = await request(app).post('/auth/login').send({ email: 'unknown@example.test' });

  assert.equal(known.status, 202);
  assert.equal(unknown.status, 202);
  assert.deepEqual(known.body, unknown.body);
});

test('per-account throttling blocks the sixth OTP request for one contact', async () => {
  const contact = 'throttle@example.test';
  const responses = [];
  for (let i = 0; i < 6; i += 1) {
    responses.push(await request(app).post('/auth/login').send({ email: contact }));
  }
  assert.deepEqual(responses.slice(0, 5).map((response) => response.status), [202, 202, 202, 202, 202]);
  assert.equal(responses[5].status, 429);
  assert.equal(responses[5].body.error.code, 'ACCOUNT_RATE_LIMITED');
});

test('server starts listening before MongoDB connection and shutdown closes HTTP and MongoDB', async () => {
  const net = require('node:net');
  const port = await new Promise((resolve, reject) => {
    const probe = net.createServer();
    probe.once('error', reject);
    probe.listen(0, '127.0.0.1', () => {
      const selected = probe.address().port;
      probe.close((error) => error ? reject(error) : resolve(selected));
    });
  });
  process.env.PORT = String(port);
  process.env.MONGODB_URI = mongo.getUri();
  const events = [];
  const originalInfo = console.info;
  console.info = (...args) => events.push(args.join(' '));
  const { start, shutdown } = require('../src/server');

  try {
    assert.equal(await start(), true);
    assert.equal(mongoose.connection.readyState, 1);
    assert.ok(events.findIndex((line) => line.includes('PGConnect API listening'))
      < events.findIndex((line) => line.includes('MongoDB connection attempt')));

    await shutdown('SIGINT');
    assert.equal(mongoose.connection.readyState, 0);
    assert.equal(events.some((line) => line.includes('SIGINT received; closing HTTP and MongoDB connections')), true);

    const isClosed = await new Promise((resolve) => {
      const socket = net.createConnection({ host: '127.0.0.1', port });
      socket.once('connect', () => { socket.destroy(); resolve(false); });
      socket.once('error', () => resolve(true));
    });
    assert.equal(isClosed, true);
  } finally {
    console.info = originalInfo;
    if (mongoose.connection.readyState !== 0) await mongoose.disconnect();
  }
});
