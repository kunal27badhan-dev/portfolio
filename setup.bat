@echo off
echo.
echo ========================================
echo  User Management System - Setup
echo ========================================
echo.

echo Creating directories...
mkdir models 2>nul
mkdir routes 2>nul
mkdir public 2>nul
mkdir public\js 2>nul
mkdir public\css 2>nul
echo   [OK] Directories created
echo.

echo Moving existing files...
move /Y index.html public\index.html 2>nul
move /Y login.html public\login.html 2>nul
move /Y register.html public\register.html 2>nul
xcopy /Y /E css\* public\css\ 2>nul
move /Y js\main.js public\js\main.js 2>nul
echo   [OK] Files moved
echo.

echo ========================================
echo  Setup Complete!
echo ========================================
echo.
echo Next steps:
echo 1. Review IMPLEMENTATION_GUIDE.md
echo 2. Create backend files (models, routes, server.js)
echo 3. Create frontend files (user-management.html, user-management.js)
echo 4. Run: npm start
echo 5. Visit: http://localhost:3000/user-management.html
echo.
pause
