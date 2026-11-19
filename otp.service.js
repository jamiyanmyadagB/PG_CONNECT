const crypto = require('node:crypto');
const otpSecret = process.env.OTP_HASH_SECRET;

if (!otpSecret || otpSecret.length < 32) {
  throw new Error('OTP_HASH_SECRET must be configured with at least 32 characters');
}

function generateOtp() {
  return String(crypto.randomInt(0, 1_000_000)).padStart(6, '0');
}

function hashOtp(code, salt) {
  return crypto.createHmac('sha256', otpSecret)
    .update(`${salt}:${code}`)
    .digest('hex');
}

function safeEqualHex(left, right) {
  if (typeof left !== 'string' || typeof right !== 'string' || left.length !== right.length
      || left.length % 2 !== 0 || !/^[a-f0-9]+$/i.test(left) || !/^[a-f0-9]+$/i.test(right)) return false;
  return crypto.timingSafeEqual(Buffer.from(left, 'hex'), Buffer.from(right, 'hex'));
}

module.exports = { generateOtp, hashOtp, safeEqualHex };
