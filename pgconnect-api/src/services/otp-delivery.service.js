async function deliverOtp({ identifier, code, purpose }) {
  const mode = process.env.OTP_DELIVERY_MODE ?? 'console';

  // Console delivery is intentionally development-only; never claim a production OTP was sent.
  if (mode === 'console' && (process.env.NODE_ENV ?? 'development') !== 'production') {
    console.info(`[DEV OTP] purpose=${purpose} identifier=${identifier} code=${code}`);
    return;
  }

  const error = new Error('OTP delivery provider is not configured');
  error.status = 503;
  error.code = 'OTP_DELIVERY_UNAVAILABLE';
  throw error;
}

module.exports = { deliverOtp };
