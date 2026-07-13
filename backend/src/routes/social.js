const express = require('express');
const { Message, Conversation, Connection, Presence } = require('../models/Social');
const { auth } = require('../middleware/auth');

const router = express.Router();

function serialize(convo) {
  const obj = convo.toObject ? convo.toObject() : convo;
  return {
    id: obj._id?.toString() || obj.id,
    participantIds: (obj.participantIds || []).map(id => id.toString()),
    participantNames: obj.participantNames || {},
    participantPhotos: obj.participantPhotos || {},
    lastMessage: obj.lastMessage || '',
    lastMessageTime: obj.lastMessageTime || 0,
    lastMessageSenderId: (obj.lastMessageSenderId || '').toString(),
    unreadCount: obj.unreadCount || {},
    isGroup: obj.isGroup || false,
    groupName: obj.groupName || '',
    groupPhotoUrl: obj.groupPhotoUrl || ''
  };
}

function serializeMessage(msg) {
  const obj = msg.toObject ? msg.toObject() : msg;
  return {
    id: obj._id?.toString() || obj.id,
    conversationId: (obj.conversationId || '').toString(),
    senderId: (obj.senderId || '').toString(),
    senderName: obj.senderName || '',
    senderPhotoUrl: obj.senderPhotoUrl || '',
    text: obj.text || '',
    imageUrl: obj.imageUrl || '',
    timestamp: obj.timestamp || obj.createdAt?.getTime() || Date.now(),
    messageType: obj.messageType || 'TEXT',
    readBy: (obj.readBy || []).map(id => id.toString())
  };
}

function serializeConnection(conn) {
  const obj = conn.toObject ? conn.toObject() : conn;
  return {
    id: obj._id?.toString() || obj.id,
    requesterId: obj.requesterId.toString(),
    requesterName: obj.requesterName || '',
    requesterPhotoUrl: obj.requesterPhotoUrl || '',
    recipientId: obj.recipientId.toString(),
    status: obj.status || 'PENDING',
    timestamp: obj.timestamp || obj.createdAt?.getTime() || Date.now(),
    connectionType: obj.connectionType || 'FRIEND'
  };
}

// Conversations
router.get('/conversations', auth, async (req, res) => {
  const convos = await Conversation.find({
    participantIds: req.user._id.toString()
  }).sort({ lastMessageTime: -1 }).limit(50);
  res.json({ conversations: convos.map(serialize) });
});

router.post('/conversations', auth, async (req, res) => {
  const { participantId, participantName, participantPhoto } = req.body;
  const uid = req.user._id.toString();
  const existing = await Conversation.findOne({
    participantIds: { $all: [uid, participantId], $size: 2 }
  });
  if (existing) return res.json({ conversation: serialize(existing) });
  const convo = new Conversation({
    participantIds: [uid, participantId],
    participantNames: { [uid]: req.user.name, [participantId]: participantName },
    participantPhotos: { [participantId]: participantPhoto || '' },
    lastMessageTime: Date.now(),
    unreadCount: { [uid]: 0, [participantId]: 0 }
  });
  await convo.save();
  res.status(201).json({ conversation: serialize(convo) });
});

// Messages
router.get('/conversations/:id/messages', auth, async (req, res) => {
  const messages = await Message.find({
    conversationId: req.params.id
  }).sort({ timestamp: 1 }).limit(100);
  res.json({ messages: messages.map(serializeMessage) });
});

router.post('/conversations/:id/messages', auth, async (req, res) => {
  const msg = new Message({
    conversationId: req.params.id,
    senderId: req.user._id,
    senderName: req.user.name,
    senderPhotoUrl: req.user.profilePhotoUrl,
    text: req.body.text,
    messageType: req.body.messageType || 'TEXT',
    timestamp: Date.now()
  });
  await msg.save();
  await Conversation.findByIdAndUpdate(req.params.id, {
    lastMessage: req.body.text,
    lastMessageTime: Date.now(),
    lastMessageSenderId: req.user._id.toString()
  });
  res.status(201).json({ message: serializeMessage(msg) });
});

// Connections
router.get('/connections', auth, async (req, res) => {
  const uid = req.user._id.toString();
  const conns = await Connection.find({
    $or: [{ requesterId: uid }, { recipientId: uid }]
  }).sort({ timestamp: -1 });
  res.json({ connections: conns.map(serializeConnection) });
});

router.post('/connections', auth, async (req, res) => {
  const { recipientId, connectionType } = req.body;
  const uid = req.user._id.toString();
  const existing = await Connection.findOne({
    $or: [
      { requesterId: uid, recipientId },
      { requesterId: recipientId, recipientId: uid }
    ]
  });
  if (existing) return res.status(400).json({ error: 'Connection already exists' });
  const conn = new Connection({
    requesterId: uid,
    requesterName: req.user.name,
    requesterPhotoUrl: req.user.profilePhotoUrl || '',
    recipientId,
    connectionType: connectionType || 'FRIEND',
    timestamp: Date.now()
  });
  await conn.save();
  res.status(201).json({ connection: serializeConnection(conn) });
});

// Presence
router.put('/presence', auth, async (req, res) => {
  const { isOnline, currentStationId, statusMessage } = req.body;
  await Presence.findOneAndUpdate(
    { userId: req.user._id.toString() },
    { userId: req.user._id.toString(), isOnline, lastSeen: Date.now(), currentStationId, statusMessage },
    { upsert: true }
  );
  res.json({ success: true });
});

router.get('/presence/:userId', auth, async (req, res) => {
  const presence = await Presence.findOne({ userId: req.params.userId });
  if (!presence) return res.json({ presence: null });
  const obj = presence.toObject();
  res.json({ presence: {
    userId: obj.userId,
    isOnline: obj.isOnline,
    lastSeen: obj.lastSeen || 0,
    currentStationId: obj.currentStationId || '',
    statusMessage: obj.statusMessage || ''
  }});
});

module.exports = router;
