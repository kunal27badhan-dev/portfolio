# User Management System - Setup Script
# Run this in PowerShell from the portfolio directory

Write-Host "🚀 Setting up User Management System..." -ForegroundColor Green

# Create directories
Write-Host "`n📁 Creating directories..." -ForegroundColor Cyan
New-Item -ItemType Directory -Force -Path "models" | Out-Null
New-Item -ItemType Directory -Force -Path "routes" | Out-Null
New-Item -ItemType Directory -Force -Path "public" | Out-Null
New-Item -ItemType Directory -Force -Path "public\js" | Out-Null
New-Item -ItemType Directory -Force -Path "public\css" | Out-Null
Write-Host "   ✓ Directories created" -ForegroundColor Green

# Move existing files to public
Write-Host "`n📦 Moving files to public folder..." -ForegroundColor Cyan
Move-Item -Path "index.html" -Destination "public\index.html" -Force -ErrorAction SilentlyContinue
Move-Item -Path "login.html" -Destination "public\login.html" -Force -ErrorAction SilentlyContinue
Move-Item -Path "register.html" -Destination "public\register.html" -Force -ErrorAction SilentlyContinue
Move-Item -Path "css\*" -Destination "public\css\" -Force -ErrorAction SilentlyContinue
Move-Item -Path "js\main.js" -Destination "public\js\main.js" -Force -ErrorAction SilentlyContinue
Write-Host "   ✓ Files moved" -ForegroundColor Green

Write-Host "`n✅ Setup complete!" -ForegroundColor Green
Write-Host "`nNext steps:" -ForegroundColor Yellow
Write-Host "1. Check IMPLEMENTATION_GUIDE.md for all file contents"
Write-Host "2. Create the files manually or ask me to create them"
Write-Host "3. Run: npm start"
Write-Host "4. Visit: http://localhost:3000/user-management.html"
