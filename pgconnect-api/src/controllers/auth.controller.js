const crypto = require('node:crypto');
const User = require('../models/user.model');
const OtpChallenge = require('../models/otp-challenge.model');
const RefreshSession = require('../models/refresh-session.model');
const { generateOtp, hashOtp, safeEqualHex } = require('../services/otp.service');
const { deliverOtp } = require('../services/otp-delivery.service');
const { createTokenPair, verifyRefreshToken, hashToken } = require('../services/token.service');

const OTP_TTL_MINUTES = 5;
const MAX_OTP_ATTEMPTS = 5;

function normalizeIdentity({ email, phone }) {
  return email ? email.trim().toLowerCase() : phone.trim();
}

function identityQuery(identifier) {
  return identifier.includes('@') ? { email: identifier } : { phone: identifier };
}

async function startChallenge(user, purpose) {
  const identifier = user.email || user.phone;
  const salt = crypto.randomBytes(16).toString('hex');
  const code = generateOtp();
  const expiresAt = new Date(Date.now() + OTP_TTL_MINUTES * 60_000);

  await OtpChallenge.updateMany(
    { user: user._id, purpose, consumedAt: null },
    { $set: { consumedAt: new Date() } },
  );
  await OtpChallenge.create({
    user: user._id,
    identifier,
    purpose,
    codeHash: hashOtp(code, salt),
    salt,
    expiresAt,
  });

  try {
    await deliverOtp({ identifier, code, purpose });
  } catch (error) {
    await OtpChallenge.updateOne({ user: user._id, purpose, consumedAt: null }, { $set: { consumedAt: new Date() } });
    throw error;
  }
}

async function startChallengeWithoutEnumeration(user, purpose) {
  try {
    await startChallenge(user, purpose);
  } catch (error) {
    if (error.code !== 'OTP_DELIVERY_UNAVAILABLE') throw error;
    // Do not reveal whether a matching account exists when delivery is unconfigured.
    console.warn(`OTP delivery unavailable for ${purpose}; contact omitted`);
  }
}

function genericRegistrationResponse(res) {
  return res.status(202).json({
    message: 'If the account is eligible, a verification code will be sent',
    expiresInSeconds: OTP_TTL_MINUTES * 60,
  });
}

async function register(req, res, next) {
  try {
    const { fullName, email, phone } = req.body;
    const identity = normalizeIdentity({ email, phone });
    const existing = await User.findOne(identityQuery(identity));
    if (existing) {
      if (!existing.isVerified && existing.isActive) await startChallengeWithoutEnumeration(existing, 'register');
      return genericRegistrationResponse(res);
    }

    // Public registration is always resident. Owner/caretaker provisioning must be privileged and is not self-service.
    const user = await User.create({ fullName, email, phone, role: 'resident', isVerified: false });
    await startChallengeWithoutEnumeration(user, 'register');
    return genericRegistrationResponse(res);
  } catch (error) {
    if (error.code === 11000) {
      return genericRegistrationResponse(res);
    }
    return next(error);
  }
}

async function requestLoginCode(req, res, next) {
  try {
    const identifier = normalizeIdentity(req.body);
    const user = await User.findOne(identityQuery(identifier));
    // Always return the same response for unknown, inactive, or unverified accounts to reduce account enumeration.
    if (user && user.isActive && user.isVerified) await startChallengeWithoutEnumeration(user, 'login');
    return res.status(202).json({ message: 'If the account is eligible, a verification code will be sent', expiresInSeconds: OTP_TTL_MINUTES * 60 });
  } catch (error) {
    return next(error);
  }
}

async function verifyCode(req, res, next) {
  try {
    const identifier = normalizeIdentity(req.body);
    const challenge = await OtpChallenge.findOne({
      identifier,
      purpose: req.body.purpose,
      consumedAt: null,
      expiresAt: { $gt: new Date() },
      attempts: { $lt: MAX_OTP_ATTEMPTS },
    }).sort({ createdAt: -1 }).select('+codeHash +salt');

    if (!challenge) {
      return res.status(401).json({ error: { code: 'INVALID_OTP', message: 'Code is invalid or expired' } });
    }

    // Increment before comparison so parallel guesses cannot exceed the attempt budget.
    const claimed = await OtpChallenge.findOneAndUpdate(
      { _id: challenge._id, consumedAt: null, attempts: { $lt: MAX_OTP_ATTEMPTS }, expiresAt: { $gt: new Date() } },
      { $inc: { attempts: 1 } },
      { new: true },
    ).select('+codeHash +salt');
    if (!claimed || !safeEqualHex(hashOtp(req.body.code, claimed.salt), claimed.codeHash)) {
      return res.status(401).json({ error: { code: 'INVALID_OTP', message: 'Code is invalid or expired' } });
    }

    const consumed = await OtpChallenge.updateOne({ _id: claimed._id, consumedAt: null }, { $set: { consumedAt: new Date() } });
    if (consumed.modifiedCount !== 1) {
      return res.status(401).json({ error: { code: 'INVALID_OTP', message: 'Code is invalid or expired' } });
    }

    const user = await User.findById(claimed.user);
    if (!user || !user.isActive) {
      return res.status(401).json({ error: { code: 'UNAUTHORIZED', message: 'Account is unavailable' } });
    }
    if (req.body.purpose === 'register') user.isVerified = true;
    user.lastLoginAt = new Date();
    await user.save();

    const pair = createTokenPair(user);
    const decoded = verifyRefreshToken(pair.refreshToken);
    await RefreshSession.create({
      user: user._id,
      jti: pair.jti,
      tokenHash: hashToken(pair.refreshToken),
      expiresAt: new Date(decoded.exp * 1000),
      userAgent: req.get('user-agent'),
      ipAddress: req.ip,
    });

    return res.json({
      accessToken: pair.accessToken,
      refreshToken: pair.refreshToken,
      tokenType: 'Bearer',
      user: { id: String(user._id), fullName: user.fullName, email: user.email, phone: user.phone, role: user.role },
    });
  } catch (error) {
    return next(error);
  }
}

async function refresh(req, res, next) {
  try {
    let claims;
    try {
      claims = verifyRefreshToken(req.body.refreshToken);
    } catch (_error) {
      return res.status(401).json({ error: { code: 'INVALID_REFRESH_TOKEN', message: 'Refresh token is invalid or expired' } });
    }
    if (claims.typ !== 'refresh' || !claims.sub || !claims.jti) {
      return res.status(401).json({ error: { code: 'INVALID_REFRESH_TOKEN', message: 'Refresh token is invalid or expired' } });
    }

    const existing = await RefreshSession.findOne({ user: claims.sub, jti: claims.jti, revokedAt: null })
      .select('+tokenHash');
    if (!existing || !safeEqualHex(hashToken(req.body.refreshToken), existing.tokenHash)) {
      return res.status(401).json({ error: { code: 'INVALID_REFRESH_TOKEN', message: 'Refresh token is invalid or expired' } });
    }

    const user = await User.findById(claims.sub);
    if (!user || !user.isActive || !user.isVerified || existing.expiresAt <= new Date()) {
      await RefreshSession.updateOne({ _id: existing._id }, { $set: { revokedAt: new Date() } });
      return res.status(401).json({ error: { code: 'UNAUTHORIZED', message: 'Account or session is unavailable' } });
    }

    const pair = createTokenPair(user);
    const decoded = verifyRefreshToken(pair.refreshToken);
    // Compare-and-swap on the old jti ensures a refresh token can only be rotated once.
    const rotated = await RefreshSession.updateOne(
      { _id: existing._id, jti: claims.jti, tokenHash: hashToken(req.body.refreshToken), revokedAt: null },
      { $set: { jti: pair.jti, tokenHash: hashToken(pair.refreshToken), expiresAt: new Date(decoded.exp * 1000) } },
    );
    if (rotated.modifiedCount !== 1) {
      return res.status(401).json({ error: { code: 'INVALID_REFRESH_TOKEN', message: 'Refresh token is invalid or expired' } });
    }
    return res.json({ accessToken: pair.accessToken, refreshToken: pair.refreshToken, tokenType: 'Bearer' });
  } catch (error) {
    return next(error);
  }
}

async function logout(req, res, next) {
  try {
    let claims;
    try {
      claims = verifyRefreshToken(req.body.refreshToken);
    } catch (_error) {
      return res.status(204).end();
    }
    if (claims.typ === 'refresh' && claims.sub && claims.jti) {
      await RefreshSession.updateOne(
        { user: claims.sub, jti: claims.jti, revokedAt: null },
        { $set: { revokedAt: new Date() } },
      );
    }
    return res.status(204).end();
  } catch (error) {
    return next(error);
  }
}

async function me(req, res) {
  const user = req.user;
  return res.json({ user: { id: String(user._id), fullName: user.fullName, email: user.email, phone: user.phone, role: user.role } });
}

module.exports = { register, requestLoginCode, verifyCode, refresh, logout, me };
