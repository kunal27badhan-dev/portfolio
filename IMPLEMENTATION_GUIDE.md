# User Management System - Complete Implementation Guide

## Step 1: Create Directory Structure

Create these folders in E:\New folder (2)\portfolio:
- models
- routes  
- public
- public\js

## Step 2: Create Backend Files

### File: models\User.js
```javascript
const mongoose = require('mongoose');

const UserSchema = new mongoose.Schema({
  username: {
    type: String,
    required: true
  },
  password: {
    type: String,
    required: true
  },
  email: {
    type: String,
    required: true
  },
  city: {
    type: String,
    required: true
  },
  department: {
    type: String,
    required: true
  }
}, {
  timestamps: true
});

module.exports = mongoose.model('User', UserSchema);
```

### File: routes\userRoutes.js
```javascript
const express = require('express');
const router = express.Router();
const User = require('../models/User');

// CREATE - Add new user
router.post('/users', async (req, res) => {
  try {
    const user = new User(req.body);
    await user.save();
    res.status(201).json(user);
  } catch (error) {
    res.status(400).json({ error: error.message });
  }
});

// READ - Get all users
router.get('/users', async (req, res) => {
  try {
    const users = await User.find();
    res.json(users);
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// UPDATE - Update user by ID
router.put('/users/:id', async (req, res) => {
  try {
    const user = await User.findByIdAndUpdate(
      req.params.id,
      req.body,
      { new: true, runValidators: true }
    );
    if (!user) {
      return res.status(404).json({ error: 'User not found' });
    }
    res.json(user);
  } catch (error) {
    res.status(400).json({ error: error.message });
  }
});

// DELETE - Delete user by ID
router.delete('/users/:id', async (req, res) => {
  try {
    const user = await User.findByIdAndDelete(req.params.id);
    if (!user) {
      return res.status(404).json({ error: 'User not found' });
    }
    res.json({ message: 'User deleted successfully', user });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

module.exports = router;
```

### File: server.js (in root folder)
```javascript
const express = require('express');
const mongoose = require('mongoose');
const bodyParser = require('body-parser');
const path = require('path');
const userRoutes = require('./routes/userRoutes');

const app = express();
const PORT = 3000;

// Middleware
app.use(bodyParser.json());
app.use(bodyParser.urlencoded({ extended: true }));

// Serve static files from public folder
app.use(express.static('public'));

// MongoDB connection
mongoose.connect('mongodb://127.0.0.1:27017/testdb', {
  useNewUrlParser: true,
  useUnifiedTopology: true
})
.then(() => console.log('✅ MongoDB connected successfully'))
.catch(err => console.error('❌ MongoDB connection error:', err));

// API routes
app.use('/api', userRoutes);

// Start server
app.listen(PORT, () => {
  console.log(`🚀 Server running on http://localhost:${PORT}`);
  console.log(`📂 User Management: http://localhost:${PORT}/user-management.html`);
});
```

## Step 3: Move Existing Files to public folder

Move these files from root to public folder:
- index.html → public\index.html
- login.html → public\login.html
- register.html → public\register.html
- css\ folder → public\css\
- js\main.js → public\js\main.js

## Step 4: Create Frontend Files

### File: public\user-management.html
```html
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width,initial-scale=1.0"/>
  <title>User Management System</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,700;0,900;1,400&family=DM+Sans:wght@300;400;500;600&display=swap" rel="stylesheet">
  <script src="https://cdn.tailwindcss.com"></script>
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"/>
  <link rel="stylesheet" href="css/style.css"/>
  <script>
    tailwind.config = {
      darkMode:'class',
      theme:{ extend:{ fontFamily:{ display:['"Playfair Display"','serif'], body:['"DM Sans"','sans-serif'] } } }
    }
  </script>
</head>
<body class="font-body">
  
  <!-- Navbar -->
  <nav id="navbar" class="fixed top-0 left-0 right-0 z-50">
    <div class="max-w-7xl mx-auto px-6 py-4 flex items-center justify-between">
      <a href="index.html" class="font-display font-black text-xl text-white tracking-wide">
        <span style="color:var(--c-accent)">K</span>B
      </a>
      <a href="index.html" class="btn-outline px-6 py-2 rounded-full text-sm font-semibold">
        <i class="fa fa-arrow-left mr-2"></i>Back to Portfolio
      </a>
    </div>
  </nav>

  <!-- Main Content -->
  <section class="relative min-h-screen pt-28 pb-16 px-6 overflow-hidden">
    <div class="hero-bg absolute inset-0"></div>
    <div class="hero-overlay absolute inset-0"></div>
    
    <div class="max-w-6xl mx-auto relative z-10">
      
      <!-- Header -->
      <div class="text-center mb-12">
        <h1 class="font-display font-black text-5xl md:text-6xl text-white mb-4">
          User <span class="grad-text">Management</span>
        </h1>
        <p class="text-white/80 text-lg">Full CRUD Operations with MongoDB</p>
      </div>

      <!-- User Form -->
      <div class="glass-light rounded-2xl p-8 mb-12 max-w-2xl mx-auto">
        <h2 class="font-display text-2xl font-bold mb-6" style="color:var(--c-primary)">
          <i class="fa fa-user-plus mr-2" style="color:var(--c-accent)"></i>
          <span id="form-title">Add New User</span>
        </h2>
        
        <form id="user-form" class="space-y-4">
          <input type="hidden" id="user-id" value="">
          
          <div>
            <label class="block text-sm font-medium mb-2" style="color:var(--c-primary)">Username</label>
            <input type="text" id="username" required 
              class="w-full px-4 py-3 rounded-lg glass-light focus:outline-none focus:ring-2 text-white"
              style="border:1px solid rgba(172,200,162,0.2);--tw-ring-color:var(--c-accent)"
              placeholder="Enter username">
          </div>
          
          <div>
            <label class="block text-sm font-medium mb-2" style="color:var(--c-primary)">Password</label>
            <input type="password" id="password" required 
              class="w-full px-4 py-3 rounded-lg glass-light focus:outline-none focus:ring-2 text-white"
              style="border:1px solid rgba(172,200,162,0.2);--tw-ring-color:var(--c-accent)"
              placeholder="Enter password">
          </div>
          
          <div>
            <label class="block text-sm font-medium mb-2" style="color:var(--c-primary)">Email</label>
            <input type="email" id="email" required 
              class="w-full px-4 py-3 rounded-lg glass-light focus:outline-none focus:ring-2 text-white"
              style="border:1px solid rgba(172,200,162,0.2);--tw-ring-color:var(--c-accent)"
              placeholder="Enter email">
          </div>
          
          <div class="grid md:grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium mb-2" style="color:var(--c-primary)">City</label>
              <input type="text" id="city" required 
                class="w-full px-4 py-3 rounded-lg glass-light focus:outline-none focus:ring-2 text-white"
                style="border:1px solid rgba(172,200,162,0.2);--tw-ring-color:var(--c-accent)"
                placeholder="Enter city">
            </div>
            
            <div>
              <label class="block text-sm font-medium mb-2" style="color:var(--c-primary)">Department</label>
              <input type="text" id="department" required 
                class="w-full px-4 py-3 rounded-lg glass-light focus:outline-none focus:ring-2 text-white"
                style="border:1px solid rgba(172,200,162,0.2);--tw-ring-color:var(--c-accent)"
                placeholder="Enter department">
            </div>
          </div>
          
          <div class="flex gap-3 pt-4">
            <button type="submit" class="btn-glow px-8 py-3 rounded-full font-semibold text-sm flex-1">
              <i class="fa fa-save mr-2"></i><span id="submit-btn-text">Add User</span>
            </button>
            <button type="button" id="cancel-btn" class="btn-outline px-8 py-3 rounded-full font-semibold text-sm hidden">
              <i class="fa fa-times mr-2"></i>Cancel
            </button>
          </div>
        </form>
      </div>

      <!-- Users Table -->
      <div class="glass-light rounded-2xl p-8">
        <h2 class="font-display text-2xl font-bold mb-6" style="color:var(--c-primary)">
          <i class="fa fa-users mr-2" style="color:var(--c-accent)"></i>Active Users
        </h2>
        
        <div id="loading" class="text-center py-8 hidden">
          <i class="fa fa-spinner fa-spin text-3xl" style="color:var(--c-accent)"></i>
          <p class="text-white/60 mt-3">Loading users...</p>
        </div>
        
        <div id="no-users" class="text-center py-8 hidden">
          <i class="fa fa-inbox text-5xl mb-4" style="color:rgba(172,200,162,0.3)"></i>
          <p class="text-white/60">No users found. Add your first user!</p>
        </div>
        
        <div id="users-table-container" class="overflow-x-auto">
          <table class="w-full" id="users-table">
            <thead>
              <tr class="border-b" style="border-color:rgba(172,200,162,0.2)">
                <th class="text-left py-3 px-4 font-semibold" style="color:var(--c-accent)">Username</th>
                <th class="text-left py-3 px-4 font-semibold" style="color:var(--c-accent)">Email</th>
                <th class="text-left py-3 px-4 font-semibold" style="color:var(--c-accent)">City</th>
                <th class="text-left py-3 px-4 font-semibold" style="color:var(--c-accent)">Department</th>
                <th class="text-center py-3 px-4 font-semibold" style="color:var(--c-accent)">Actions</th>
              </tr>
            </thead>
            <tbody id="users-body" class="text-white/90">
              <!-- Users will be populated here -->
            </tbody>
          </table>
        </div>
      </div>
      
    </div>
  </section>

  <script src="js/user-management.js"></script>
</body>
</html>
```

### File: public\js\user-management.js
```javascript
// API Base URL
const API_URL = '/api/users';

// Form elements
const form = document.getElementById('user-form');
const formTitle = document.getElementById('form-title');
const submitBtnText = document.getElementById('submit-btn-text');
const cancelBtn = document.getElementById('cancel-btn');
const userIdInput = document.getElementById('user-id');

// Input fields
const usernameInput = document.getElementById('username');
const passwordInput = document.getElementById('password');
const emailInput = document.getElementById('email');
const cityInput = document.getElementById('city');
const departmentInput = document.getElementById('department');

// Table elements
const usersBody = document.getElementById('users-body');
const loading = document.getElementById('loading');
const noUsers = document.getElementById('no-users');
const usersTableContainer = document.getElementById('users-table-container');

// Load users on page load
document.addEventListener('DOMContentLoaded', () => {
  loadUsers();
});

// Form submit handler
form.addEventListener('submit', async (e) => {
  e.preventDefault();
  
  const userId = userIdInput.value;
  const userData = {
    username: usernameInput.value,
    password: passwordInput.value,
    email: emailInput.value,
    city: cityInput.value,
    department: departmentInput.value
  };
  
  if (userId) {
    // Update existing user
    await updateUser(userId, userData);
  } else {
    // Create new user
    await createUser(userData);
  }
});

// Cancel edit
cancelBtn.addEventListener('click', () => {
  resetForm();
});

// CREATE - Add new user
async function createUser(userData) {
  try {
    const response = await fetch(API_URL, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(userData)
    });
    
    if (!response.ok) throw new Error('Failed to create user');
    
    const user = await response.json();
    console.log('User created:', user);
    
    showNotification('User added successfully!', 'success');
    resetForm();
    loadUsers();
  } catch (error) {
    console.error('Error creating user:', error);
    showNotification('Failed to add user', 'error');
  }
}

// READ - Get all users
async function loadUsers() {
  loading.classList.remove('hidden');
  noUsers.classList.add('hidden');
  usersTableContainer.classList.add('hidden');
  
  try {
    const response = await fetch(API_URL);
    if (!response.ok) throw new Error('Failed to fetch users');
    
    const users = await response.json();
    displayUsers(users);
  } catch (error) {
    console.error('Error loading users:', error);
    showNotification('Failed to load users', 'error');
  } finally {
    loading.classList.add('hidden');
  }
}

// Display users in table
function displayUsers(users) {
  if (users.length === 0) {
    noUsers.classList.remove('hidden');
    usersTableContainer.classList.add('hidden');
    return;
  }
  
  noUsers.classList.add('hidden');
  usersTableContainer.classList.remove('hidden');
  
  usersBody.innerHTML = users.map(user => `
    <tr class="border-b hover:bg-white/5 transition-colors" style="border-color:rgba(172,200,162,0.1)">
      <td class="py-4 px-4">${escapeHtml(user.username)}</td>
      <td class="py-4 px-4">${escapeHtml(user.email)}</td>
      <td class="py-4 px-4">${escapeHtml(user.city)}</td>
      <td class="py-4 px-4">${escapeHtml(user.department)}</td>
      <td class="py-4 px-4 text-center">
        <button onclick="editUser('${user._id}')" class="btn-solid text-xs px-4 py-2 rounded-full mr-2">
          <i class="fa fa-edit"></i> Edit
        </button>
        <button onclick="deleteUser('${user._id}')" class="bg-red-600/80 hover:bg-red-600 text-white text-xs px-4 py-2 rounded-full transition-all">
          <i class="fa fa-trash"></i> Delete
        </button>
      </td>
    </tr>
  `).join('');
}

// UPDATE - Edit user
async function editUser(userId) {
  try {
    const response = await fetch(`${API_URL}/${userId}`);
    if (!response.ok) {
      // If single user endpoint doesn't exist, get from all users
      const allResponse = await fetch(API_URL);
      const users = await allResponse.json();
      const user = users.find(u => u._id === userId);
      if (!user) throw new Error('User not found');
      fillForm(user);
      return;
    }
    
    const user = await response.json();
    fillForm(user);
  } catch (error) {
    console.error('Error loading user:', error);
    showNotification('Failed to load user data', 'error');
  }
}

function fillForm(user) {
  userIdInput.value = user._id;
  usernameInput.value = user.username;
  passwordInput.value = user.password;
  emailInput.value = user.email;
  cityInput.value = user.city;
  departmentInput.value = user.department;
  
  formTitle.textContent = 'Edit User';
  submitBtnText.textContent = 'Update User';
  cancelBtn.classList.remove('hidden');
  
  // Scroll to form
  form.scrollIntoView({ behavior: 'smooth', block: 'center' });
}

async function updateUser(userId, userData) {
  try {
    const response = await fetch(`${API_URL}/${userId}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(userData)
    });
    
    if (!response.ok) throw new Error('Failed to update user');
    
    const user = await response.json();
    console.log('User updated:', user);
    
    showNotification('User updated successfully!', 'success');
    resetForm();
    loadUsers();
  } catch (error) {
    console.error('Error updating user:', error);
    showNotification('Failed to update user', 'error');
  }
}

// DELETE - Remove user
async function deleteUser(userId) {
  if (!confirm('Are you sure you want to delete this user? This action cannot be undone.')) {
    return;
  }
  
  try {
    const response = await fetch(`${API_URL}/${userId}`, {
      method: 'DELETE'
    });
    
    if (!response.ok) throw new Error('Failed to delete user');
    
    showNotification('User deleted successfully!', 'success');
    loadUsers();
  } catch (error) {
    console.error('Error deleting user:', error);
    showNotification('Failed to delete user', 'error');
  }
}

// Helper functions
function resetForm() {
  form.reset();
  userIdInput.value = '';
  formTitle.textContent = 'Add New User';
  submitBtnText.textContent = 'Add User';
  cancelBtn.classList.add('hidden');
}

function showNotification(message, type = 'info') {
  // Simple alert for now - you can enhance this with a toast notification
  const emoji = type === 'success' ? '✅' : type === 'error' ? '❌' : 'ℹ️';
  alert(`${emoji} ${message}`);
}

function escapeHtml(text) {
  const div = document.createElement('div');
  div.textContent = text;
  return div.innerHTML;
}
```

## Step 5: Update package.json

Add this to the "scripts" section:
```json
"scripts": {
  "test": "echo \"Error: no test specified\" && exit 1",
  "start": "node server.js"
}
```

## Step 6: Update index.html Projects Section

Find the projects section (around line 279) and add this new project card after Project 1:

```html
<!-- Project 2: User Management -->
<div class="proj-card glass-light rounded-2xl overflow-hidden reveal" data-delay=".2">
  <div class="h-48 flex items-center justify-center relative overflow-hidden" style="background:linear-gradient(135deg,#1F3A34,#1A2517)">
    <div class="absolute inset-0" style="background:radial-gradient(circle at 50% 50%,rgba(172,200,162,.18),transparent)"></div>
    <i class="fa fa-database text-5xl" style="color:rgba(172,200,162,.5)"></i>
  </div>
  <div class="p-6">
    <div class="flex gap-2 mb-3 flex-wrap">
      <span class="proj-badge">Node.js</span><span class="proj-badge">MongoDB</span><span class="proj-badge">Express</span>
    </div>
    <h3 class="font-display font-bold text-xl mb-2" style="color:var(--c-primary)">User Management System</h3>
    <p class="text-sm text-gray-500 dark:text-gray-400 leading-relaxed mb-4">Full CRUD application with MongoDB, Express REST API, and modern frontend. Create, read, update, and delete users with real-time database operations.</p>
    <div class="flex gap-3 items-center">
      <a href="user-management.html" class="btn-solid text-xs px-4 py-2 rounded-full font-semibold"><i class="fa fa-play mr-1"></i>Live Demo</a>
    </div>
  </div>
</div>
```

## Step 7: Start MongoDB

Make sure MongoDB is running:
```bash
mongod
```

## Step 8: Start the Server

```bash
npm start
```

## Step 9: Access the Application

- Portfolio: http://localhost:3000/
- User Management: http://localhost:3000/user-management.html

## Testing Checklist

✅ Server starts without errors
✅ MongoDB connects successfully
✅ Can create new users
✅ Users list displays correctly
✅ Can edit existing users
✅ Can delete users (with confirmation)
✅ Form validation works
✅ Navigation between portfolio and user management works
