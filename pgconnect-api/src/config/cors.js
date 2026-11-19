const cors = require('cors');

function parseAllowedOrigins(value = '') {
  const entries = String(value)
    .split(',')
    .map((origin) => origin.trim())
    .filter(Boolean);
  if (entries.includes('*')) {
    if (entries.length !== 1) throw new Error('CORS_ORIGIN cannot combine wildcard and explicit origins');
    return new Set(['*']);
  }

  const origins = new Set();
  for (const entry of entries) {
    let parsed;
    try {
      parsed = new URL(entry);
    } catch (_error) {
      throw new Error(`Invalid CORS origin: ${entry}`);
    }
    if (!['http:', 'https:'].includes(parsed.protocol) || parsed.origin !== entry) {
      throw new Error(`CORS origin must be an HTTP(S) origin without a path: ${entry}`);
    }
    origins.add(parsed.origin);
  }
  return origins;
}

function createCorsMiddleware(value = process.env.CORS_ORIGIN ?? '', nodeEnv = process.env.NODE_ENV ?? 'development') {
  const origins = parseAllowedOrigins(value);
  if (nodeEnv === 'production' && origins.has('*')) {
    throw new Error('CORS_ORIGIN must be an explicit allowlist in production');
  }

  return cors({
    origin(origin, callback) {
      if (!origin || origins.has('*') || origins.has(origin)) return callback(null, true);
      const error = new Error('Origin is not allowed');
      error.status = 403;
      error.code = 'CORS_ORIGIN_NOT_ALLOWED';
      return callback(error);
    },
    credentials: false,
  });
}

module.exports = { parseAllowedOrigins, createCorsMiddleware };
