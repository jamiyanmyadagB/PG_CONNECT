const test = require('node:test');
const assert = require('node:assert/strict');

process.env.JWT_ACCESS_SECRET = 'test-access-secret-which-is-at-least-32-characters';
process.env.JWT_REFRESH_SECRET = 'test-refresh-secret-which-is-at-least-32-characters';
process.env.OTP_HASH_SECRET = 'test-otp-hash-secret-at-least-32-characters';

const { generateOtp, hashOtp, safeEqualHex } = require('../src/services/otp.service');
const { createTokenPair, verifyAccessToken, verifyRefreshToken, hashToken } = require('../src/services/token.service');

test('OTP generation returns six decimal digits and its salted digest compares safely', () => {
  const code = generateOtp();
  assert.match(code, /^\d{6}$/);
  const salt = 'test-salt';
  const digest = hashOtp(code, salt);
  assert.equal(safeEqualHex(hashOtp(code, salt), digest), true);
  assert.equal(safeEqualHex(hashOtp('000000', salt), digest), false);
  assert.equal(safeEqualHex('not-hex', digest), false);
});

test('token pair has correct access/refresh claims and only opaque digest is suitable for persistence', () => {
  const user = { _id: '507f1f77bcf86cd799439011', role: 'resident' };
  const pair = createTokenPair(user);
  const access = verifyAccessToken(pair.accessToken);
  const refresh = verifyRefreshToken(pair.refreshToken);
  assert.equal(access.sub, user._id);
  assert.equal(access.role, 'resident');
  assert.equal(access.typ, 'access');
  assert.equal(refresh.sub, user._id);
  assert.equal(refresh.typ, 'refresh');
  assert.equal(refresh.jti, pair.jti);
  assert.notEqual(hashToken(pair.refreshToken), pair.refreshToken);
  assert.throws(() => verifyAccessToken(pair.refreshToken));
});
