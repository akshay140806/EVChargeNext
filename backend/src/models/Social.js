const mongoose = require('mongoose');

const messageSchema = new mongoose.Schema({
  conversationId: { type: mongoose.Schema.Types.ObjectId, ref: 'Conversation', required: true },
  senderId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
  senderName: String,
  senderPhotoUrl: String,
  text: { type: String, default: '' },
  imageUrl: { type: String, default: '' },
  messageType: { type: String, enum: ['TEXT', 'IMAGE', 'LOCATION', 'STATION_SHARE', 'SYSTEM'], default: 'TEXT' },
  readBy: [{ type: mongoose.Schema.Types.ObjectId, ref: 'User' }],
  timestamp: { type: Number, default: Date.now }
}, { timestamps: true });

const conversationSchema = new mongoose.Schema({
  participantIds: [{ type: String }],
  participantNames: { type: Map, of: String },
  participantPhotos: { type: Map, of: String, default: {} },
  lastMessage: { type: String, default: '' },
  lastMessageTime: { type: Number, default: 0 },
  lastMessageSenderId: { type: String, default: '' },
  unreadCount: { type: Map, of: Number, default: {} },
  stationContext: { type: Map, of: String },
  isGroup: { type: Boolean, default: false },
  groupName: String,
  groupPhotoUrl: String
}, { timestamps: true });

conversationSchema.set('toJSON', {
  transform: (doc, ret) => {
    ret.id = ret._id.toString();
    ret.participantIds = (ret.participantIds || []).map(id => id.toString());
    return ret;
  }
});

const connectionSchema = new mongoose.Schema({
  requesterId: { type: String, required: true },
  requesterName: String,
  requesterPhotoUrl: String,
  recipientId: { type: String, required: true },
  status: { type: String, enum: ['PENDING', 'ACCEPTED', 'BLOCKED', 'DECLINED'], default: 'PENDING' },
  connectionType: { type: String, enum: ['FRIEND', 'MECHANIC', 'SHOWROOM', 'EV_OWNER', 'FOLLOWING'], default: 'FRIEND' },
  timestamp: { type: Number, default: Date.now }
}, { timestamps: true });

connectionSchema.set('toJSON', {
  transform: (doc, ret) => {
    ret.id = ret._id.toString();
    return ret;
  }
});

const presenceSchema = new mongoose.Schema({
  userId: { type: String, unique: true },
  isOnline: { type: Boolean, default: false },
  lastSeen: { type: Number, default: Date.now },
  currentStationId: String,
  statusMessage: String
}, { timestamps: true });

module.exports = {
  Message: mongoose.model('Message', messageSchema),
  Conversation: mongoose.model('Conversation', conversationSchema),
  Connection: mongoose.model('Connection', connectionSchema),
  Presence: mongoose.model('Presence', presenceSchema)
};
