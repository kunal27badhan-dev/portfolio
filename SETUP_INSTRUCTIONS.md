# 🚀 Quick Setup Instructions

## IMPORTANT: Follow these steps in order

### Step 1: Create Folder Structure
**Run this command in your terminal (from the portfolio folder):**

```batch
setup.bat
```

This will create the necessary folders and move existing files.

### Step 2: Create Backend Files

**Create: `models\User.js`**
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

**Create: `routes\userRoutes.js`**
```javascript
const express = require('express');
const router = express.Router();
const User = require('../models/User');

// CREATE
router.post('/users', async (req, res) => {
  try {
    const user = new User(req.body);
    await user.save();
    res.status(201).json(user);
  } catch (error) {
    res.status(400).json({ error: error.message });
  }
});

// READ
router.get('/users', async (req, res) => {
  try {
    const users = await User.find();
    res.json(users);
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// UPDATE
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

// DELETE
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

### Step 3: Create Frontend Files

**See IMPLEMENTATION_GUIDE.md for:**
- `public\user-management.html` (complete HTML)
- `public\js\user-management.js` (complete JavaScript)

### Step 4: Update Portfolio

Add the User Management project card to `public\index.html` in the projects section (see IMPLEMENTATION_GUIDE.md line 6 for exact code)

### Step 5: Start the Application

1. **Start MongoDB** (in a separate terminal):
   ```
   mongod
   ```

2. **Start the Node.js server**:
   ```
   npm start
   ```

3. **Open in browser**:
   - Portfolio: http://localhost:3000/
   - User Management: http://localhost:3000/user-management.html

## ✅ Files Created by Me:
- ✅ server.js (Express server)
- ✅ package.json (updated with start script)
- ✅ setup.bat (folder creation script)
- ✅ IMPLEMENTATION_GUIDE.md (complete reference)

## 📝 Files YOU Need to Create:
Copy the code from IMPLEMENTATION_GUIDE.md for these files:
1. models\User.js
2. routes\userRoutes.js  
3. public\user-management.html
4. public\js\user-management.js

Then update public\index.html to add the project card.

## Need Help?
All file contents are in **IMPLEMENTATION_GUIDE.md** - just copy and paste!
