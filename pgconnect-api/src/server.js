const mongoose = require('mongoose');

let server;
let mongoTask;
let stopping = false;
let retryTimer;
let wakeRetry;

function waitForRetry(milliseconds) {
  return new Promise((resolve) => {
    wakeRetry = resolve;
    retryTimer = setTimeout(() => {
      retryTimer = undefined;
      wakeRetry = undefined;
      resolve();
    }, milliseconds);
  });
}

async function connectWithRetry(mongoUri) {
  let attempt = 0;
  let delayMs = 1_000;
  while (!stopping) {
    attempt += 1;
    console.info(`MongoDB connection attempt ${attempt}`);
    try {
      await mongoose.connect(mongoUri, { serverSelectionTimeoutMS: 3_000 });
      console.info('MongoDB connected');
      return;
    } catch (error) {
      if (stopping) return;
      // Never print the URI or connection credentials in startup logs.
      console.error(`MongoDB attempt ${attempt} failed (${error.name}); retrying in ${delayMs} ms`);
      await waitForRetry(delayMs);
      delayMs = Math.min(delayMs * 2, 15_000);
    }
  }
}

async function start() {
  try {
    // Load/validate dotenv and secrets inside this catch boundary, not at module import time.
    const config = require('./env');
    const app = require('./app');

    await new Promise((resolve, reject) => {
      server = app.listen(config.port, resolve);
      server.once('error', reject);
    });
    console.info(`PGConnect API listening on port ${config.port} (${config.nodeEnv})`);

    // Start serving health checks before the initial database connection attempt.
    mongoTask = connectWithRetry(config.mongoUri);
    mongoTask.catch((error) => console.error('MongoDB retry loop stopped unexpectedly:', error.name));
    return true;
  } catch (error) {
    console.error(`PGConnect startup failed: ${error.message}`);
    if (server?.listening) await new Promise((resolve) => server.close(resolve));
    process.exitCode = 1;
    return false;
  }
}

async function shutdown(signal) {
  if (stopping) return;
  stopping = true;
  console.info(`${signal} received; closing HTTP and MongoDB connections`);
  if (retryTimer) {
    clearTimeout(retryTimer);
    retryTimer = undefined;
    const resume = wakeRetry;
    wakeRetry = undefined;
    resume?.();
  }
  if (server?.listening) await new Promise((resolve) => server.close(resolve));
  await mongoose.disconnect();
  if (mongoTask) await mongoTask.catch(() => {});
  process.exitCode = 0;
}

if (require.main === module) {
  process.once('SIGINT', () => { void shutdown('SIGINT'); });
  process.once('SIGTERM', () => { void shutdown('SIGTERM'); });
  void start();
}

module.exports = { start, shutdown, connectWithRetry };