const express = require('express');
const { CommunityPost } = require('../models/Community');
const { auth, optionalAuth } = require('../middleware/auth');

const router = express.Router();

function serializePost(post) {
  const obj = post.toObject ? post.toObject() : post;
  return {
    id: obj._id?.toString() || obj.id,
    authorId: obj.authorId?.toString() || '',
    authorName: obj.authorName || '',
    authorPhone: obj.authorPhone || '',
    authorPhotoUrl: obj.authorPhotoUrl || '',
    authorRole: obj.authorRole || '',
    content: obj.content || '',
    imageUrl: obj.imageUrl || '',
    likes: obj.likes || 0,
    timestamp: obj.createdAt?.getTime() || Date.now(),
    category: obj.category || 'General'
  };
}

router.get('/posts', optionalAuth, async (req, res) => {
  try {
    const { category } = req.query;
    const filter = {};
    if (category && category !== 'All') filter.category = category;
    const posts = await CommunityPost.find(filter).sort({ createdAt: -1 }).limit(50);
    res.json({ posts: posts.map(serializePost) });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

router.post('/posts', auth, async (req, res) => {
  try {
    const post = new CommunityPost({
      authorId: req.user._id,
      authorName: req.user.name,
      authorPhone: req.user.phone || '',
      authorPhotoUrl: req.user.profilePhotoUrl || '',
      content: req.body.content,
      imageUrl: req.body.imageUrl || '',
      category: req.body.category || 'General'
    });
    await post.save();
    res.status(201).json({ post: serializePost(post) });
  } catch (error) {
    res.status(400).json({ error: error.message });
  }
});

router.post('/posts/:id/like', auth, async (req, res) => {
  try {
    const post = await CommunityPost.findByIdAndUpdate(
      req.params.id,
      { $inc: { likes: 1 } },
      { new: true }
    );
    res.json({ post: serializePost(post) });
  } catch (error) {
    res.status(400).json({ error: error.message });
  }
});

router.get('/categories', async (req, res) => {
  const categories = await CommunityPost.distinct('category');
  res.json({ categories: ['All', ...categories.sort()] });
});

module.exports = router;
