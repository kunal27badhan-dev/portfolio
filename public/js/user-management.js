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
    // Get all users and find the one we need
    const response = await fetch(API_URL);
    const users = await response.json();
    const user = users.find(u => u._id === userId);
    
    if (!user) throw new Error('User not found');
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
  const emoji = type === 'success' ? '✅' : type === 'error' ? '❌' : 'ℹ️';
  alert(`${emoji} ${message}`);
}

function escapeHtml(text) {
  const div = document.createElement('div');
  div.textContent = text;
  return div.innerHTML;
}
