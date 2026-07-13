const express = require('express');
const jwt = require('jsonwebtoken');
const User = require('../models/User');
const { auth } = require('../middleware/auth');

const router = express.Router();

function generateToken(userId) {
  return jwt.sign({ userId }, process.env.JWT_SECRET, { expiresIn: process.env.JWT_EXPIRES_IN });
}

function serialize(user) {
  const obj = user.toObject ? user.toObject() : user;
  return {
    uid: obj._id?.toString() || obj.uid,
    name: obj.name || '',
    email: obj.email || '',
    phone: obj.phone || '',
    aadhaarVerified: obj.aadhaarVerified || false,
    carModel: obj.carModel || '',
    carBrand: obj.carBrand || '',
    profilePhotoUrl: obj.profilePhotoUrl || '',
    licenseUrl: obj.licenseUrl || '',
    rcUrl: obj.rcUrl || '',
    verified: obj.verified || false
  };
}

router.post('/register', async (req, res) => {
  try {
    const { name, email, phone, password, carModel, carBrand } = req.body;
    if (!name || !password) {
      return res.status(400).json({ error: 'Name and password are required' });
    }
    if (password.length < 6) {
      return res.status(400).json({ error: 'Password must be at least 6 characters' });
    }
    const existing = email ? await User.findOne({ email }) : await User.findOne({ phone });
    if (existing) {
      return res.status(400).json({ error: 'Account already exists with this email/phone' });
    }
    const user = new User({ name, email, phone, password, carModel, carBrand });
    await user.save();
    const token = generateToken(user._id);
    res.status(201).json({ user: serialize(user), token });
  } catch (error) {
    res.status(400).json({ error: error.message });
  }
});

router.post('/login', async (req, res) => {
  try {
    const { email, phone, password } = req.body;
    if ((!email && !phone) || !password) {
      return res.status(400).json({ error: 'Email/phone and password are required' });
    }
    const user = email ? await User.findOne({ email }) : await User.findOne({ phone });
    if (!user) {
      return res.status(401).json({ error: 'Invalid credentials' });
    }
    const isMatch = await user.comparePassword(password);
    if (!isMatch) {
      return res.status(401).json({ error: 'Invalid credentials' });
    }
    const token = generateToken(user._id);
    res.json({ user: serialize(user), token });
  } catch (error) {
    res.status(400).json({ error: error.message });
  }
});

router.get('/profile', auth, async (req, res) => {
  res.json({ user: serialize(req.user) });
});

router.put('/profile', auth, async (req, res) => {
  const updates = ['name', 'email', 'phone', 'carModel', 'carBrand'];
  updates.forEach(field => {
    if (req.body[field] !== undefined) req.user[field] = req.body[field];
  });
  await req.user.save();
  res.json({ user: serialize(req.user) });
});

router.put('/password', auth, async (req, res) => {
  const { currentPassword, newPassword } = req.body;
  const isMatch = await req.user.comparePassword(currentPassword);
  if (!isMatch) return res.status(400).json({ error: 'Current password is incorrect' });
  if (newPassword.length < 6) return res.status(400).json({ error: 'Password must be at least 6 characters' });
  req.user.password = newPassword;
  await req.user.save();
  res.json({ success: true, message: 'Password updated' });
});

router.delete('/account', auth, async (req, res) => {
  await req.user.deleteOne();
  res.json({ success: true, message: 'Account deleted' });
});

module.exports = router;
