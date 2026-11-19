const express = require('express');
const rateLimit = require('express-rate-limit');
const { z } = require('zod');
const controller = require('../controllers/auth.controller');
const { authenticate } = require('../middleware/auth.middleware');
const { createAccountThrottle } = require('../services/account-throttle.service');

const router = express.Router();
const otpLimiter = rateLimit({ windowMs: 15 * 60_000, limit: 10, standardHeaders: 'draft-8', legacyHeaders: false });
const authLimiter = rateLimit({ windowMs: 15 * 60_000, limit: 30, standardHeaders: 'draft-8', legacyHeaders: false });
const accountOtpLimiter = createAccountThrottle({ scope: 'otp', windowMs: 15 * 60_000, limit: 5 });
const email = z.string().trim().email().max(254).transform((value) => value.toLowerCase());
const phone = z.string().trim().regex(/^\+[1-9]\d{7,14}$/, 'Phone must be in E.164 format');
const contactFields = { email: email.optional(), phone: phone.optional() };
const contactSchema = z.object(contactFields).refine((v) => Boolean(v.email || v.phone), 'Provide email or phone').refine((v) => !(v.email && v.phone), 'Provide only one contact identifier');

function validate(schema) {
  return (req, res, next) => {
    const parsed = schema.safeParse(req.body);
    if (!parsed.success) {
      return res.status(400).json({
        error: {
          code: 'VALIDATION_ERROR',
          message: 'Request body is invalid',
          details: parsed.error.issues.map((issue) => ({ field: issue.path.join('.'), message: issue.message })),
        },
      });
    }
    req.body = parsed.data;
    return next();
  };
}

const registerSchema = z.object({
  fullName: z.string().trim().min(2).max(100),
  ...contactFields,
}).refine((v) => Boolean(v.email || v.phone), 'Provide email or phone')
  .refine((v) => !(v.email && v.phone), 'Provide only one contact identifier');
const verifySchema = z.object({
  ...contactFields,
  code: z.string().regex(/^\d{6}$/),
  purpose: z.enum(['register', 'login']),
}).refine((v) => Boolean(v.email || v.phone), 'Provide email or phone')
  .refine((v) => !(v.email && v.phone), 'Provide only one contact identifier');
const refreshSchema = z.object({ refreshToken: z.string().min(20).max(4096) });

router.post('/register', otpLimiter, validate(registerSchema), accountOtpLimiter, controller.register);
router.post('/login', otpLimiter, validate(contactSchema), accountOtpLimiter, controller.requestLoginCode);
router.post('/otp/verify', otpLimiter, validate(verifySchema), accountOtpLimiter, controller.verifyCode);
router.post('/refresh', authLimiter, validate(refreshSchema), controller.refresh);
router.post('/logout', authLimiter, validate(refreshSchema), controller.logout);
router.get('/me', authenticate, controller.me);

module.exports = router;
