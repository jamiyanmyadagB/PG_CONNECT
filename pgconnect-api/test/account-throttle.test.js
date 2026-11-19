const test = require('node:test');
const assert = require('node:assert/strict');
const { createMemoryThrottleStore, accountKey } = require('../src/services/account-throttle.service');

test('account throttle store enforces a limit and resets after the window', async () => {
  const store = createMemoryThrottleStore();
  const key = accountKey('otp-test', 'Resident@example.test');
  const options = { windowMs: 1_000, limit: 2, now: 10_000 };

  assert.equal((await store.consume(key, options)).allowed, true);
  assert.equal((await store.consume(key, options)).allowed, true);
  assert.equal((await store.consume(key, options)).allowed, false);
  assert.equal((await store.consume(key, { ...options, now: 11_001 })).allowed, true);
});
