require('dotenv').config();
const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');
const http = require('http');
const { Server } = require('socket.io');
const authRoutes = require('./routes/auth');
const stationRoutes = require('./routes/stations');
const expenseRoutes = require('./routes/expenses');
const socialRoutes = require('./routes/social');
const communityRoutes = require('./routes/community');

const app = express();
const server = http.createServer(app);
const io = new Server(server, { cors: { origin: '*', methods: ['GET', 'POST'] } });

app.use(cors());
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true }));

// Health check
app.get('/api/health', (req, res) => res.json({ status: 'ok', timestamp: new Date().toISOString() }));

// Routes
app.use('/api/auth', authRoutes);
app.use('/api/stations', stationRoutes);
app.use('/api/expenses', expenseRoutes);
app.use('/api/social', socialRoutes);
app.use('/api/community', communityRoutes);

// Socket.io for real-time messaging
const onlineUsers = new Map();
io.on('connection', (socket) => {
  console.log('User connected:', socket.id);
  socket.on('register', (userId) => {
    onlineUsers.set(userId, socket.id);
    io.emit('userOnline', { userId, isOnline: true });
  });
  socket.on('joinConversation', (conversationId) => {
    socket.join(conversationId);
  });
  socket.on('sendMessage', (data) => {
    io.to(data.conversationId).emit('newMessage', data);
  });
  socket.on('typing', (data) => {
    socket.to(data.conversationId).emit('userTyping', data);
  });
  socket.on('disconnect', () => {
    onlineUsers.forEach((val, key) => {
      if (val === socket.id) {
        onlineUsers.delete(key);
        io.emit('userOnline', { userId: key, isOnline: false });
      }
    });
  });
});

// Connect to MongoDB and start server
const PORT = process.env.PORT || 3000;

async function startServer() {
  try {
    console.log('Connecting to MongoDB Atlas...');
    await mongoose.connect(process.env.MONGODB_URI, {
      serverSelectionTimeoutMS: 5000 // 5 seconds timeout
    });
    console.log('MongoDB connected successfully');
  } catch (err) {
    console.error('MongoDB connection to Atlas failed:', err.message);
    console.log('Falling back to local in-memory MongoDB Server for development...');
    
    try {
      const { MongoMemoryServer } = require('mongodb-memory-server');
      const mongoServer = await MongoMemoryServer.create();
      const mongoUri = mongoServer.getUri();
      console.log(`In-memory MongoDB Server running at: ${mongoUri}`);
      
      await mongoose.connect(mongoUri);
      console.log('Connected to in-memory MongoDB');
      
      // Seed default Tamil Nadu charging stations to the in-memory database
      const { seedData } = require('./seed');
      console.log('Seeding in-memory database with default stations...');
      await seedData();
    } catch (fallbackErr) {
      console.error('Failed to initialize in-memory MongoDB fallback:', fallbackErr);
      process.exit(1);
    }
  }

  server.listen(PORT, () => console.log(`Server running on port ${PORT}`));
}

startServer();

module.exports = { app, server, io };
