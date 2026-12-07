const test = require('node:test');
const assert = require('node:assert/strict');
const request = require('supertest');

process.env.CORS_ORIGIN = 'https://allowed.example,https://second.example';
process.env.NODE_ENV = 'test';
process.env.JWT_ACCESS_SECRET = 'app-test-access-secret-0123456789-abcdefgh';
process.env.JWT_REFRESH_SECRET = 'app-test-refresh-secret-0123456789-abcdefgh';
process.env.OTP_HASH_SECRET = 'app-test-otp-hash-secret-0123456789-abcdefgh';

const app = require('../src/app');
const { parseAllowedOrigins, createCorsMiddleware } = require('../src/config/cors');

test('CORS allowlist parses comma-separated origins and rejects malformed entries', () => {
  assert.deepEqual([...parseAllowedOrigins('https://a.example, https://b.example')], [
    'https://a.example',
    'https://b.example',
  ]);
  assert.throws(() => parseAllowedOrigins('https://a.example/path'), /without a path/);
  assert.throws(() => parseAllowedOrigins('*,https://a.example'), /cannot combine wildcard/);
  assert.throws(() => createCorsMiddleware('*', 'production'), /explicit allowlist/);
});

test('CORS returns the allow-origin header for an allowlisted browser origin', async () => {
  const response = await request(app).get('/').set('Origin', 'https://allowed.example');
  assert.equal(response.status, 200);
  assert.equal(response.headers['access-control-allow-origin'], 'https://allowed.example');
  assert.equal(response.headers['access-control-allow-credentials'], undefined);
});

test('CORS rejects an unlisted browser origin without reflecting it', async () => {
  const response = await request(app).get('/').set('Origin', 'https://attacker.example');
  assert.equal(response.status, 403);
  assert.equal(response.headers['access-control-allow-origin'], undefined);
  assert.deepEqual(response.body, {
    error: { code: 'CORS_ORIGIN_NOT_ALLOWED', message: 'Origin is not allowed' },
  });
});

test('health is live while MongoDB is disconnected and readiness returns 503', async () => {
  const health = await request(app).get('/health').expect(200);
  assert.deepEqual(health.body, { status: 'degraded', db: 'disconnected' });

  const ready = await request(app).get('/ready').expect(503);
  assert.deepEqual(ready.body, { status: 'not_ready', db: 'disconnected' });
});
