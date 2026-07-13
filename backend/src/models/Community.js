const mongoose = require('mongoose');

const crowdUpdateSchema = new mongoose.Schema({
  stationId: { type: String, required: true },
  message: { type: String, required: true },
  author: { type: String, default: '' },
  authorId: { type: mongoose.Schema.Types.ObjectId, ref: 'User' }
}, { timestamps: true });

crowdUpdateSchema.index({ stationId: 1, createdAt: -1 });

const communityPostSchema = new mongoose.Schema({
  authorId: { type: mongoose.Schema.Types.ObjectId, ref: 'User' },
  authorName: String,
  authorPhone: String,
  authorPhotoUrl: String,
  authorRole: String,
  content: { type: String, required: true },
  imageUrl: String,
  likes: { type: Number, default: 0 },
  category: { type: String, default: 'General' }
}, { timestamps: true });

module.exports = {
  CrowdUpdate: mongoose.model('CrowdUpdate', crowdUpdateSchema),
  CommunityPost: mongoose.model('CommunityPost', communityPostSchema)
};
