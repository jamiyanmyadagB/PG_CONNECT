const mongoose = require('mongoose');

const userSchema = new mongoose.Schema({
  fullName: { type: String, required: true, trim: true, minlength: 2, maxlength: 100 },
  email: { type: String, trim: true, lowercase: true, maxlength: 254 },
  phone: { type: String, trim: true, match: /^\+[1-9]\d{7,14}$/ },
  role: {
    type: String,
    enum: ['resident', 'caretaker', 'owner'],
    default: 'resident',
    required: true,
    index: true,
  },
  isVerified: { type: Boolean, default: false, required: true },
  isActive: { type: Boolean, default: true, required: true },
  lastLoginAt: { type: Date },
}, { timestamps: true, versionKey: false });

userSchema.pre('validate', function ensureContact(next) {
  if (!this.email && !this.phone) {
    this.invalidate('email', 'Provide an email address or an E.164 phone number');
    this.invalidate('phone', 'Provide an email address or an E.164 phone number');
  }
  next();
});

// Sparse partial unique indexes permit either contact method while preventing duplicate accounts.
userSchema.index({ email: 1 }, { unique: true, partialFilterExpression: { email: { $type: 'string' } } });
userSchema.index({ phone: 1 }, { unique: true, partialFilterExpression: { phone: { $type: 'string' } } });
userSchema.index({ role: 1, isActive: 1 });
userSchema.index({ createdAt: -1 });

module.exports = mongoose.models.User || mongoose.model('User', userSchema);
