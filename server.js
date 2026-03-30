const express = require('express');
const mongoose = require('mongoose');
const bodyParser = require('body-parser');
const path = require('path');

const app = express();
const PORT = 3000;

// Middleware
app.use(bodyParser.json());
app.use(bodyParser.urlencoded({ extended: true }));

// Serve static files from public folder
app.use(express.static('public'));

// MongoDB connection
mongoose.connect('mongodb://127.0.0.1:27017/testdb')
.then(() => console.log('✅ MongoDB connected successfully to testdb'))
.catch(err => console.error('❌ MongoDB connection error:', err));

// Import routes after mongoose is set up
const userRoutes = require('./routes/userRoutes');

// API routes
app.use('/api', userRoutes);

// Fallback route for root
app.get('/', (req, res) => {
  res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

// Start server
app.listen(PORT, () => {
  console.log('\n========================================');
  console.log('🚀 Server running successfully!');
  console.log('========================================');
  console.log(`📂 Portfolio:       http://localhost:${PORT}/`);
  console.log(`👥 User Management: http://localhost:${PORT}/user-management.html`);
  console.log(`🔌 API Endpoint:    http://localhost:${PORT}/api/users`);
  console.log('========================================\n');
});
