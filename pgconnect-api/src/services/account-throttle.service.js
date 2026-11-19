const crypto = require('node:crypto');

function createMemoryThrottleStore() {
  const records = new Map();

  return {
    async consume(key, { windowMs, limit, now = Date.now() }) {
      let record = records.get(key);
      if (!record || record.resetAt <= now) {
        record = { count: 0, resetAt: now + windowMs };
        records.set(key, record);
      }
      record.count += 1;
      return {
        allowed: record.count <= limit,
        remaining: Math.max(0, limit - record.count),
        resetAt: record.resetAt,
      };
    },
    async clear() {
      records.clear();
    },
  };
}

const defaultStore = createMemoryThrottleStore();

function accountKey(scope, identity) {
  const normalized = identity.trim().toLowerCase();
  const secret = process.env.OTP_HASH_SECRET || 'pgconnect-account-throttle-test-key';
  const digest = crypto.createHmac('sha256', secret).update(normalized).digest('hex');
  return `${scope}:${digest}`;
}

function createAccountThrottle({
  store = defaultStore,
  scope = 'otp',
  windowMs = 15 * 60_000,
  limit = 5,
} = {}) {
  return async function accountThrottle(req, res, next) {
    const identity = req.body.email || req.body.phone;
    if (!identity) return next();

    try {
      const result = await store.consume(accountKey(scope, identity), { windowMs, limit });
      res.set('RateLimit-Policy', `${limit};w=${Math.ceil(windowMs / 1000)}`);
      res.set('RateLimit-Remaining', String(result.remaining));
      res.set('RateLimit-Reset', String(Math.max(0, Math.ceil((result.resetAt - Date.now()) / 1000))));
      if (!result.allowed) {
        return res.status(429).json({
          error: { code: 'ACCOUNT_RATE_LIMITED', message: 'Too many requests for this contact; try again later' },
        });
      }
      return next();
    } catch (error) {
      return next(error);
    }
  };
}

module.exports = { createMemoryThrottleStore, createAccountThrottle, accountKey };
