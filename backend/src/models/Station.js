const mongoose = require('mongoose');

const chargerSchema = new mongoose.Schema({
  power: String,
  price: String
}, { _id: false });

const stationSchema = new mongoose.Schema({
  name: { type: String, required: true },
  address: { type: String, required: true },
  city: { type: String, required: true },
  network: { type: String, required: true },
  totalPorts: { type: Number, required: true },
  availablePorts: { type: Number, required: true },
  chargers: [chargerSchema],
  amenities: [String],
  rating: { type: Number, default: 4.0 },
  lat: { type: Number, required: true },
  lng: { type: Number, required: true },
  type: { type: String, enum: ['City', 'Highway'], default: 'City' },
  imageUrls: [String],
  isActive: { type: Boolean, default: true }
}, { timestamps: true });

stationSchema.index({ city: 1, type: 1, network: 1 });

module.exports = mongoose.model('Station', stationSchema);
