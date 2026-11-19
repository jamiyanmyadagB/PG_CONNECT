const User = require('../models/user.model');
const { verifyAccessToken } = require('../services/token.service');

async function authenticate(req, res, next) {
  const header = req.get('authorization') || '';
  const match = /^Bearer\s+(.+)$/i.exec(header);
  if (!match) return res.status(401).json({ error: { code: 'UNAUTHORIZED', message: 'Authentication required' } });

  let claims;
  try {
    claims = verifyAccessToken(match[1]);
  } catch (_error) {
    return res.status(401).json({ error: { code: 'INVALID_TOKEN', message: 'Invalid or expired access token' } });
  }
  if (claims.typ !== 'access' || !claims.sub) {
    return res.status(401).json({ error: { code: 'INVALID_TOKEN', message: 'Invalid access token' } });
  }

  try {
    // Resolve current account status and role so disabling an account or changing its role takes effect promptly.
    const user = await User.findById(claims.sub).select('_id fullName role isActive isVerified email phone');
    if (!user || !user.isActive || !user.isVerified) {
      return res.status(401).json({ error: { code: 'UNAUTHORIZED', message: 'Account is unavailable' } });
    }

    req.auth = { userId: String(user._id), role: user.role };
    req.user = user;
    return next();
  } catch (error) {
    return next(error);
  }
}

function requireRoles(...roles) {
  return (req, res, next) => {
    if (!req.auth || !roles.includes(req.auth.role)) {
      return res.status(403).json({ error: { code: 'FORBIDDEN', message: 'Insufficient permissions' } });
    }
    return next();
  };
}

module.exports = { authenticate, requireRoles };
