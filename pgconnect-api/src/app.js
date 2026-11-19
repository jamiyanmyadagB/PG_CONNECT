const express = require('express');
const cors = require('cors');
const healthRoutes = require('./routes/health.routes');
const authRoutes = require('./routes/auth.routes');

const app = express();

app.disable('x-powered-by');
app.use(cors({ origin: process.env.CORS_ORIGIN ?? '*', credentials: false }));
app.use(express.json({ limit: '1mb' }));
app.use(express.urlencoded({ extended: false, limit: '1mb' }));

app.get('/', (_req, res) => {
  res.json({ service: 'pgconnect-api', message: 'PGConnect API is running' });
});
app.use('/health', healthRoutes);
app.get('/ready', healthRoutes.readinessHandler);
app.use('/auth', authRoutes);

app.use((_req, res) => {
  res.status(404).json({ error: { code: 'NOT_FOUND', message: 'Route not found' } });
});

app.use((err, _req, res, _next) => {
  // Avoid leaking stack traces or internal error details in production responses.
  const status = Number.isInteger(err.status) ? err.status : 500;
  res.status(status).json({
    error: {
      code: err.code ?? 'INTERNAL_SERVER_ERROR',
      message: process.env.NODE_ENV === 'production' && status === 500
        ? 'An unexpected error occurred'
        : err.message ?? 'An unexpected error occurred',
    },
  });
});

module.exports = app;
