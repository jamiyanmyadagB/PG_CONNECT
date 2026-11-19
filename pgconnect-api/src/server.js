const config = require('./config/env');
const app = require('./app');
const mongoose = require('mongoose');

let server;

async function start() {
  await mongoose.connect(config.mongoUri, {
    serverSelectionTimeoutMS: 10_000,
  });

  server = app.listen(config.port, () => {
    console.log(`PGConnect API listening on port ${config.port} (${config.nodeEnv})`);
  });
}

async function shutdown(signal) {
  console.log(`${signal} received; shutting down PGConnect API`);
  if (server) {
    await new Promise((resolve) => server.close(resolve));
  }
  await mongoose.disconnect();
  process.exit(0);
}

process.once('SIGINT', () => shutdown('SIGINT'));
process.once('SIGTERM', () => shutdown('SIGTERM'));

start().catch((error) => {
  console.error('Failed to start PGConnect API:', error.message);
  process.exitCode = 1;
});
