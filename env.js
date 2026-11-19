const path = require('node:path');

// Load the API-local env file; deployment environments can inject variables directly.
require('dotenv').config({ path: path.resolve(process.cwd(), '.env') });

function required(name, fallback) {
  const value = process.env[name] ?? fallback;
  if (!value) throw new Error(`Missing required environment variable: ${name}`);
  return value;
}

const port = Number(process.env.PORT ?? 4000);
if (!Number.isInteger(port) || port < 1 || port > 65535) {
  throw new Error('PORT must be an integer between 1 and 65535');
}

module.exports = Object.freeze({
  nodeEnv: process.env.NODE_ENV ?? 'development',
  port,
  mongoUri: required('MONGODB_URI', 'mongodb://127.0.0.1:27017/pgconnect'),
  corsOrigin: process.env.CORS_ORIGIN ?? '*',
});
