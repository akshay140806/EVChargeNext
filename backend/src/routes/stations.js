const express = require('express');
const Station = require('../models/Station');
const { CrowdUpdate } = require('../models/Community');
const { auth, optionalAuth } = require('../middleware/auth');

const router = express.Router();

function serialize(station) {
  const obj = station.toObject ? station.toObject() : station;
  return {
    id: obj._id?.toString() || obj.id,
    name: obj.name || '',
    address: obj.address || '',
    city: obj.city || '',
    network: obj.network || '',
    totalPorts: obj.totalPorts || 0,
    availablePorts: obj.availablePorts || 0,
    chargers: obj.chargers || [],
    amenities: obj.amenities || [],
    rating: obj.rating || 4.0,
    lat: obj.lat || 0,
    lng: obj.lng || 0,
    type: obj.type === 'Highway' ? 'Highway' : 'City',
    stationStatus: (obj.availablePorts || 0) > 0 ? 'AVAILABLE' : 'OCCUPIED',
    isActive: obj.isActive !== false,
    crowdStatus: obj.crowdStatus || '',
    crowdTimestamp: obj.crowdTimestamp || 0,
    crowdAuthor: obj.crowdAuthor || ''
  };
}

router.get('/', optionalAuth, async (req, res) => {
  try {
    const { city, type, network } = req.query;
    const filter = {};
    if (city && city !== 'All') filter.city = city;
    if (type && type !== 'All') filter.type = type;
    if (network && network !== 'All') filter.network = network;
    filter.isActive = true;
    const stations = await Station.find(filter).sort({ rating: -1 });
    const crowdUpdates = await CrowdUpdate.find({
      createdAt: { $gte: new Date(Date.now() - 30 * 60 * 1000) }
    }).sort({ createdAt: -1 });
    const crowdMap = {};
    crowdUpdates.forEach(c => {
      const obj = c.toObject();
      crowdMap[obj.stationId] = {
        message: obj.message || '',
        timestamp: obj.createdAt?.getTime() || obj.timestamp || 0,
        author: obj.author || ''
      };
    });
    const result = stations.map(s => {
      const serialized = serialize(s);
      const crowd = crowdMap[serialized.id];
      if (crowd) {
        serialized.crowdStatus = crowd.message;
        serialized.crowdTimestamp = crowd.timestamp;
        serialized.crowdAuthor = crowd.author;
      }
      return serialized;
    });
    res.json({ stations: result });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

router.get('/cities', async (req, res) => {
  const cities = await Station.distinct('city');
  res.json({ cities: ['All', ...cities.sort()] });
});

router.get('/networks', async (req, res) => {
  const networks = await Station.distinct('network');
  res.json({ networks: ['All', ...networks.sort()] });
});

router.post('/broadcast', auth, async (req, res) => {
  try {
    const { stationId, message } = req.body;
    const update = new CrowdUpdate({
      stationId, message, author: req.user.name, authorId: req.user._id
    });
    await update.save();
    res.status(201).json({ success: true });
  } catch (error) {
    res.status(400).json({ error: error.message });
  }
});

router.put('/:id/ports', auth, async (req, res) => {
  try {
    const { availablePorts } = req.body;
    const station = await Station.findByIdAndUpdate(
      req.params.id,
      { availablePorts },
      { new: true }
    );
    res.json({ station: serialize(station) });
  } catch (error) {
    res.status(400).json({ error: error.message });
  }
});

module.exports = router;
