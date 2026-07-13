const express = require('express');
const Expense = require('../models/Expense');
const { auth } = require('../middleware/auth');

const router = express.Router();

function serialize(expense) {
  const obj = expense.toObject ? expense.toObject() : expense;
  return {
    id: obj._id?.toString() || obj.id,
    userId: obj.userId?.toString() || '',
    stationId: obj.stationId || '',
    stationName: obj.stationName || '',
    network: obj.network || '',
    energyKwh: obj.energyKwh || 0,
    costRs: obj.costRs || 0,
    timestamp: obj.timestamp || obj.createdAt?.getTime() || Date.now(),
    category: obj.category || 'charging'
  };
}

router.get('/', auth, async (req, res) => {
  try {
    const docs = await Expense.find({ userId: req.user._id })
      .sort({ timestamp: -1 }).limit(200);
    const expenses = docs.map(serialize);
    const now = Date.now();
    const weekAgo = now - 7 * 24 * 60 * 60 * 1000;
    const monthAgo = now - 30 * 24 * 60 * 60 * 1000;
    const yearAgo = now - 365 * 24 * 60 * 60 * 1000;
    const summary = {
      weeklyTotal: expenses.filter(e => e.timestamp >= weekAgo).reduce((s, e) => s + e.costRs, 0),
      monthlyTotal: expenses.filter(e => e.timestamp >= monthAgo).reduce((s, e) => s + e.costRs, 0),
      yearlyTotal: expenses.filter(e => e.timestamp >= yearAgo).reduce((s, e) => s + e.costRs, 0),
      weeklyCount: expenses.filter(e => e.timestamp >= weekAgo).length,
      monthlyCount: expenses.filter(e => e.timestamp >= monthAgo).length,
      yearlyCount: expenses.filter(e => e.timestamp >= yearAgo).length
    };
    res.json({ expenses, summary });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

router.post('/', auth, async (req, res) => {
  try {
    const expense = new Expense({
      ...req.body,
      userId: req.user._id,
      timestamp: Date.now()
    });
    await expense.save();
    res.status(201).json({ expense: serialize(expense) });
  } catch (error) {
    res.status(400).json({ error: error.message });
  }
});

router.delete('/:id', auth, async (req, res) => {
  try {
    await Expense.findOneAndDelete({ _id: req.params.id, userId: req.user._id });
    res.json({ message: 'Deleted' });
  } catch (error) {
    res.status(400).json({ error: error.message });
  }
});

module.exports = router;
