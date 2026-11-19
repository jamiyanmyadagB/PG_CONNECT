const crypto = require('node:crypto');
const jwt = require('jsonwebtoken');

const ISSUER = 'pgconnect-api';
const AUDIENCE = 'pgconnect-client';
const accessSecret = process.env.JWT_ACCESS_SECRET;
const refreshSecret = process.env.JWT_REFRESH_SECRET;

if (!accessSecret || accessSecret.length < 32 || !refreshSecret || refreshSecret.length < 32) {
  throw new Error('JWT_ACCESS_SECRET and JWT_REFRESH_SECRET must each be configured with at least 32 characters');
}
if (process.env.NODE_ENV === 'production' &&
    (accessSecret.startsWith('local-dev-') || refreshSecret.startsWith('local-dev-'))) {
  throw new Error('Production JWT secrets must be unique values, not local development examples');
}

function createTokenPair(user) {
  const jti = crypto.randomUUID();
  const accessToken = jwt.sign(
    { sub: String(user._id), role: user.role, typ: 'access' },
    accessSecret,
    { algorithm: 'HS256', expiresIn: process.env.JWT_ACCESS_TTL || '15m', issuer: ISSUER, audience: AUDIENCE },
  );
  const refreshToken = jwt.sign(
    { sub: String(user._id), typ: 'refresh', jti },
    refreshSecret,
    { algorithm: 'HS256', expiresIn: process.env.JWT_REFRESH_TTL || '30d', issuer: ISSUER, audience: AUDIENCE },
  );
  return { accessToken, refreshToken, jti };
}

function verifyAccessToken(token) {
  return jwt.verify(token, accessSecret, { algorithms: ['HS256'], issuer: ISSUER, audience: AUDIENCE });
}

function verifyRefreshToken(token) {
  return jwt.verify(token, refreshSecret, { algorithms: ['HS256'], issuer: ISSUER, audience: AUDIENCE });
}

function hashToken(token) {
  return crypto.createHash('sha256').update(token).digest('hex');
}

module.exports = { createTokenPair, verifyAccessToken, verifyRefreshToken, hashToken };
