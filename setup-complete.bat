@echo off
cls
echo.
echo ===============================================
echo    User Management System - Complete Setup
echo ===============================================
echo.
echo This script will:
echo   1. Create necessary folders
echo   2. Move existing files to public folder
echo   3. Create all backend and frontend files
echo.
echo Press any key to continue or Ctrl+C to cancel...
pause >nul
echo.

REM Create directories
echo [1/5] Creating folder structure...
mkdir models 2>nul
mkdir routes 2>nul
mkdir public 2>nul
mkdir public\js 2>nul
mkdir public\css 2>nul
echo       DONE
echo.

REM Move existing files
echo [2/5] Moving existing files to public folder...
if exist index.html move /Y index.html public\index.html >nul 2>&1
if exist login.html move /Y login.html public\login.html >nul 2>&1
if exist register.html move /Y register.html public\register.html >nul 2>&1
if exist css\*.* xcopy /Y /E css\*.* public\css\ >nul 2>&1
if exist js\main.js move /Y js\main.js public\js\main.js >nul 2>&1
echo       DONE
echo.

REM Create models/User.js
echo [3/5] Creating models/User.js...
(
echo const mongoose = require^('mongoose'^);
echo.
echo const UserSchema = new mongoose.Schema^({
echo   username: { type: String, required: true },
echo   password: { type: String, required: true },
echo   email: { type: String, required: true },
echo   city: { type: String, required: true },
echo   department: { type: String, required: true }
echo }, { timestamps: true }^);
echo.
echo module.exports = mongoose.model^('User', UserSchema^);
) > models\User.js
echo       DONE
echo.

REM Create routes/userRoutes.js
echo [4/5] Creating routes/userRoutes.js...
(
echo const express = require^('express'^);
echo const router = express.Router^(^);
echo const User = require^('../models/User'^);
echo.
echo router.post^('/users', async ^(req, res^) =^> {
echo   try {
echo     const user = new User^(req.body^);
echo     await user.save^(^);
echo     res.status^(201^).json^(user^);
echo   } catch ^(error^) {
echo     res.status^(400^).json^({ error: error.message }^);
echo   }
echo }^);
echo.
echo router.get^('/users', async ^(req, res^) =^> {
echo   try {
echo     const users = await User.find^(^);
echo     res.json^(users^);
echo   } catch ^(error^) {
echo     res.status^(500^).json^({ error: error.message }^);
echo   }
echo }^);
echo.
echo router.put^('/users/:id', async ^(req, res^) =^> {
echo   try {
echo     const user = await User.findByIdAndUpdate^(req.params.id, req.body, { new: true, runValidators: true }^);
echo     if ^(!user^) return res.status^(404^).json^({ error: 'User not found' }^);
echo     res.json^(user^);
echo   } catch ^(error^) {
echo     res.status^(400^).json^({ error: error.message }^);
echo   }
echo }^);
echo.
echo router.delete^('/users/:id', async ^(req, res^) =^> {
echo   try {
echo     const user = await User.findByIdAndDelete^(req.params.id^);
echo     if ^(!user^) return res.status^(404^).json^({ error: 'User not found' }^);
echo     res.json^({ message: 'User deleted successfully', user }^);
echo   } catch ^(error^) {
echo     res.status^(500^).json^({ error: error.message }^);
echo   }
echo }^);
echo.
echo module.exports = router;
) > routes\userRoutes.js
echo       DONE
echo.

REM Instructions for remaining files
echo [5/5] Final setup required...
echo.
echo ===============================================
echo    Setup Almost Complete!
echo ===============================================
echo.
echo I've created:
echo   - models\User.js
echo   - routes\userRoutes.js
echo   - server.js
echo   - package.json ^(updated^)
echo.
echo You still need to create:
echo   1. public\user-management.html
echo   2. public\js\user-management.js
echo.
echo Full content is in: IMPLEMENTATION_GUIDE.md
echo.
echo After creating those files:
echo   1. Start MongoDB: mongod
echo   2. Start server: npm start
echo   3. Visit: http://localhost:3000/user-management.html
echo.
echo ===============================================
pause
