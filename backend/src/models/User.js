const mongoose = require('mongoose');
const bcrypt = require('bcryptjs');

const userSchema = new mongoose.Schema({
  name: { type: String, required: true, trim: true },
  email: { type: String, unique: true, sparse: true, lowercase: true, trim: true },
  phone: { type: String, unique: true, sparse: true, trim: true },
  password: { type: String, required: true, minlength: 6 },
  aadhaarVerified: { type: Boolean, default: false },
  carModel: { type: String, default: '' },
  carBrand: { type: String, default: '' },
  profilePhotoUrl: { type: String, default: '' },
  licenseUrl: { type: String, default: '' },
  rcUrl: { type: String, default: '' },
  verified: { type: Boolean, default: false },
  role: { type: String, enum: ['user', 'mechanic', 'showroom', 'admin'], default: 'user' },
  fcmToken: { type: String, default: '' }
}, { timestamps: true });

userSchema.pre('save', async function(next) {
  if (!this.isModified('password')) return next();
  this.password = await bcrypt.hash(this.password, 12);
  next();
});

userSchema.methods.comparePassword = async function(candidatePassword) {
  return bcrypt.compare(candidatePassword, this.password);
};

userSchema.methods.toJSON = function() {
  const obj = this.toObject();
  delete obj.password;
  return obj;
};

module.exports = mongoose.model('User', userSchema);
