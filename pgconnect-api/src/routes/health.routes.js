const express = require('express');
const mongoose = require('mongoose');

const router = express.Router();

function databaseIsConnected() {
  return mongoose.connection.readyState === 1;
}

// Liveness stays HTTP 200; callers that need DB readiness should use /ready.
router.get('/', (_req, res) => {
  const connected = databaseIsConnected();
  return res.status(200).json({
    status: connected ? 'ok' : 'degraded',
    db: connected ? 'connected' : 'disconnected',
  });
});

function readinessHandler(_req, res) {
  const connected = databaseIsConnected();
  return res.status(connected ? 200 : 503).json({
    status: connected ? 'ready' : 'not_ready',
    db: connected ? 'connected' : 'disconnected',
  });
}

router.get('/ready', readinessHandler);
router.readinessHandler = readinessHandler;

module.exports = router;