const mongoose = require('mongoose');
require('dotenv').config();
const Station = require('./models/Station');

const stations = [
  { name: 'ChargeZone - Courtyard Marriott', address: 'Anna Salai, Teynampet, Chennai', city: 'Chennai', network: 'ChargeZone', totalPorts: 2, availablePorts: 2, chargers: [{ power: '60kW DC', price: '₹16/kWh' }], amenities: ['Hotel', 'Valet', 'Cafe'], rating: 4.7, lat: 13.0418, lng: 80.2534, type: 'City' },
  { name: 'ChargeZone - Fairfield Marriott OMR', address: 'Semmancheri, Rajiv Gandhi Salai, Chennai', city: 'Chennai', network: 'ChargeZone', totalPorts: 2, availablePorts: 2, chargers: [{ power: '60kW DC', price: '₹16/kWh' }], amenities: ['Hotel', 'IT Belt', 'Parking'], rating: 4.6, lat: 12.8996, lng: 80.2271, type: 'City' },
  { name: 'Tata Power - Taj Wellington Mews', address: 'Ramanujan IT City, Taramani, Chennai', city: 'Chennai', network: 'Tata Power', totalPorts: 4, availablePorts: 4, chargers: [{ power: '100kW DC', price: '₹17/kWh' }, { power: '50kW DC', price: '₹15/kWh' }], amenities: ['IT Park', 'Hotel', 'Parking'], rating: 4.8, lat: 13.01, lng: 80.245, type: 'City' },
  { name: 'Tata Power - Taj Vivanta OMR', address: 'Sholinganallur, Elcot SEZ, Chennai', city: 'Chennai', network: 'Tata Power', totalPorts: 3, availablePorts: 3, chargers: [{ power: '100kW DC', price: '₹17/kWh' }], amenities: ['Hotel', 'IT Belt'], rating: 4.7, lat: 12.901, lng: 80.2279, type: 'City' },
  { name: 'Relux Experience Centre Guindy', address: 'PRV Towers, 16/8 GST Road, Guindy, Chennai', city: 'Chennai', network: 'Relux Electric', totalPorts: 4, availablePorts: 4, chargers: [{ power: '60kW CCS2', price: '₹17/kWh' }, { power: '22kW AC', price: '₹10/kWh' }], amenities: ['Experience Centre', 'Flagship'], rating: 4.8, lat: 13.0067, lng: 80.2206, type: 'City' },
  { name: 'Zeon - VR Chennai Mall', address: 'Pillar B2-A10, Basement 2, Anna Nagar, Chennai', city: 'Chennai', network: 'Zeon Charging', totalPorts: 3, availablePorts: 3, chargers: [{ power: '50kW DC', price: '₹15/kWh' }, { power: '22kW AC', price: '₹10/kWh' }], amenities: ['Mall', 'Anna Nagar'], rating: 4.6, lat: 13.0827, lng: 80.2107, type: 'City' },
  { name: 'Statiq - Welcomhotel Chennai', address: 'Cathedral Road, Teynampet, Chennai', city: 'Chennai', network: 'Statiq', totalPorts: 2, availablePorts: 2, chargers: [{ power: '60kW DC', price: '₹15/kWh' }, { power: '22kW AC', price: '₹9/kWh' }], amenities: ['Hotel', 'Teynampet'], rating: 4.6, lat: 13.0418, lng: 80.2534, type: 'City' },
  { name: 'Tata Power - RS Puram Coimbatore', address: 'DB Road, RS Puram, Coimbatore', city: 'Coimbatore', network: 'Tata Power', totalPorts: 3, availablePorts: 3, chargers: [{ power: '100kW DC', price: '₹15/kWh' }, { power: '50kW DC', price: '₹13/kWh' }], amenities: ['Mall', 'Parking'], rating: 4.5, lat: 11.0168, lng: 76.9558, type: 'City' },
  { name: 'ChargeZone - Avinashi Road Coimbatore', address: 'Avinashi Road, Coimbatore', city: 'Coimbatore', network: 'ChargeZone', totalPorts: 4, availablePorts: 4, chargers: [{ power: '150kW DC', price: '₹16/kWh' }, { power: '100kW DC', price: '₹14/kWh' }], amenities: ['Hotel', 'Parking'], rating: 4.7, lat: 11.03, lng: 76.98, type: 'City' },
  { name: 'Tata Power - Anna Nagar Madurai', address: 'Anna Nagar, Madurai', city: 'Madurai', network: 'Tata Power', totalPorts: 2, availablePorts: 2, chargers: [{ power: '100kW DC', price: '₹15/kWh' }], amenities: ['Mall', 'Parking'], rating: 4.4, lat: 9.9252, lng: 78.1198, type: 'City' },
  { name: 'ChargeZone - Krishnagiri Highway', address: 'NH44, Krishnagiri', city: 'Salem', network: 'ChargeZone', totalPorts: 4, availablePorts: 3, chargers: [{ power: '150kW DC', price: '₹16/kWh' }, { power: '100kW DC', price: '₹14/kWh' }], amenities: ['Highway', 'Restaurant', 'Parking'], rating: 4.6, lat: 12.5266, lng: 78.2138, type: 'Highway' },
  { name: 'Zeon - Tambaram Highway', address: 'GST Road, Tambaram, Chennai', city: 'Chennai', network: 'Zeon Charging', totalPorts: 2, availablePorts: 1, chargers: [{ power: '60kW DC', price: '₹13.5/kWh' }], amenities: ['Petrol Bunk', 'Parking'], rating: 4.1, lat: 12.9249, lng: 80.1, type: 'Highway' },
  { name: 'Statiq - Madurai Bypass', address: 'Madurai Bypass Road, Madurai', city: 'Madurai', network: 'Statiq', totalPorts: 3, availablePorts: 2, chargers: [{ power: '60kW DC', price: '₹13/kWh' }, { power: '22kW AC', price: '₹10/kWh' }], amenities: ['Petrol Bunk', 'Parking'], rating: 4.0, lat: 9.9195, lng: 78.13, type: 'Highway' },
  { name: 'Tata Power - Thillai Nagar Trichy', address: 'Thillai Nagar, Trichy', city: 'Trichy', network: 'Tata Power', totalPorts: 2, availablePorts: 2, chargers: [{ power: '100kW DC', price: '₹15/kWh' }], amenities: ['Mall', 'Parking'], rating: 4.3, lat: 10.7905, lng: 78.7047, type: 'City' },
  { name: 'Relux Electric - Mettupatti Toll', address: 'Salem-Ulundurpettai Highway, Mettupatti', city: 'Salem', network: 'Relux Electric', totalPorts: 2, availablePorts: 2, chargers: [{ power: '60kW DC', price: '₹17/kWh' }], amenities: ['Toll', 'Highway', '24/7'], rating: 4.6, lat: 11.7, lng: 78.5, type: 'Highway' },
];

async function seedData() {
  await Station.deleteMany({});
  await Station.insertMany(stations);
  console.log(`Seeded ${stations.length} stations`);
}

async function seed() {
  try {
    await mongoose.connect(process.env.MONGODB_URI);
    console.log('Connected to MongoDB');
    await seedData();
    await mongoose.disconnect();
    console.log('Done');
  } catch (err) {
    console.error('Seed error:', err);
    process.exit(1);
  }
}

if (require.main === module) {
  seed();
}

module.exports = { stations, seedData };

