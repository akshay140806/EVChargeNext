const mongoose = require('mongoose');
require('dotenv').config();

/**
 * Script to clear all MongoDB collections for EVChargeNext.
 * Run with: node src/clear-db.js
 */

// Import models
const User = require('./models/User');
const Station = require('./models/Station');
const Expense = require('./models/Expense');
const { Message, Conversation, Connection, Presence } = require('./models/Social');
const { CrowdUpdate, CommunityPost } = require('./models/Community');

async function clearAllData() {
  try {
    await mongoose.connect(process.env.MONGODB_URI);
    console.log('🔗 Connected to MongoDB');

    console.log('\n🚨 WARNING: This will PERMANENTLY delete ALL data from the database!');
    console.log('Collections to be cleared:');
    console.log('  - users');
    console.log('  - stations');
    console.log('  - expenses');
    console.log('  - messages');
    console.log('  - conversations');
    console.log('  - connections');
    console.log('  - presences');
    console.log('  - crowdupdates');
    console.log('  - communityposts');
    console.log('\nAnalyzing data before clearing...\n');

    // Show counts before deletion
    const counts = {
      users: await User.countDocuments(),
      stations: await Station.countDocuments(),
      expenses: await Expense.countDocuments(),
      messages: await Message.countDocuments(),
      conversations: await Conversation.countDocuments(),
      connections: await Connection.countDocuments(),
      presences: await Presence.countDocuments(),
      crowdupdates: await CrowdUpdate.countDocuments(),
      communityposts: await CommunityPost.countDocuments()
    };

    console.log('📊 Current document counts:');
    Object.entries(counts).forEach(([col, count]) => {
      console.log(`  - ${col}: ${count} documents`);
    });
    console.log(`  TOTAL: ${Object.values(counts).reduce((a, b) => a + b, 0)} documents\n`);

    // Delete all data
    console.log('🗑️  Deleting data...\n');

    const results = await Promise.all([
      User.deleteMany({}),                         // ✅ DELETED
      Station.deleteMany({}),                      // ✅ DELETED
      Expense.deleteMany({}),                      // ✅ DELETED
      Message.deleteMany({}),                        // ✅ DELETED
      Conversation.deleteMany({}),                   // ✅ DELETED
      Connection.deleteMany({}),                     // ✅ DELETED
      Presence.deleteMany({}),                       // ✅ DELETED
      CrowdUpdate.deleteMany({}),                    // ✅ DELETED
      CommunityPost.deleteMany({})                   // ✅ DELETED
    ]);

    console.log('✅ All collections cleared successfully!');
    console.log('\n🗄️  Cleared collections summary:');
    console.log('  ~ users ... cleared');
    console.log('  ~ stations ... cleared');
    console.log('  ~ expenses ... cleared');
    console.log('  ~ messages ... cleared');
    console.log('  ~ conversations ... cleared');
    console.log('  ~ connections ... cleared');
    console.log('  ~ presences ... cleared');
    console.log('  ~ crowdupdates ... cleared');
    console.log('  ~ communityposts ... cleared');
    console.log('\n🔴 IMPORTANT: This data deletion is PERMANENT and cannot be undone.');
    console.log('   If you want to re-populate station data, run: npm run seed\n');

    await mongoose.disconnect();
    console.log('🔒 Disconnected from MongoDB');
    process.exit(0);
  } catch (err) {
    console.error('❌ Error clearing database:', err.message);
    console.error('DB_URI used:', process.env.MONGODB_URI);
    process.exit(1);
  }
}

clearAllData();
