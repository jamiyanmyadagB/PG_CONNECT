const express = require('express');
const mongoose = require('mongoose');

const router = express.Router();

// Liveness is separated from readiness so orchestration can distinguish process health
// from a temporarily unavailable database.
router.get('/', (_req, res) => {
  const databaseReady = mongoose.connection.readyState === 1;
  const payload = {
    status: databaseReady ? 'ok' : 'degraded',
    service: 'pgconnect-api',
    timestamp: new Date().toISOString(),
    dependencies: { mongodb: databaseReady ? 'connected' : 'disconnected' },
  };

  res.status(databaseReady ? 200 : 503).json(payload);
});

module.exports = router;
