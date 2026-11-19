const mongoose = require('mongoose');

const otpChallengeSchema = new mongoose.Schema({
  user: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true, index: true },
  identifier: { type: String, required: true, trim: true, lowercase: true },
  purpose: { type: String, enum: ['register', 'login'], required: true },
  codeHash: { type: String, required: true, select: false },
  salt: { type: String, required: true, select: false },
  attempts: { type: Number, default: 0, min: 0, max: 5 },
  expiresAt: { type: Date, required: true },
  consumedAt: { type: Date, default: null },
}, { timestamps: true, versionKey: false });

otpChallengeSchema.index({ identifier: 1, purpose: 1, createdAt: -1 });
otpChallengeSchema.index({ expiresAt: 1 }, { expireAfterSeconds: 0 });

module.exports = mongoose.models.OtpChallenge
  || mongoose.model('OtpChallenge', otpChallengeSchema);
