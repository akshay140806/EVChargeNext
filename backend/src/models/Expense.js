const mongoose = require('mongoose');

const expenseSchema = new mongoose.Schema({
  userId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
  stationId: { type: String, default: '' },
  stationName: { type: String, default: '' },
  network: { type: String, default: '' },
  energyKwh: { type: Number, default: 0 },
  costRs: { type: Number, required: true },
  category: { type: String, enum: ['charging', 'maintenance', 'parking', 'other'], default: 'charging' },
  timestamp: { type: Number, default: Date.now }
}, { timestamps: true });

expenseSchema.index({ userId: 1, createdAt: -1 });

module.exports = mongoose.model('Expense', expenseSchema);
