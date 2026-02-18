@echo off
echo ========================================
echo   Git Push to GitHub
echo ========================================

cd /d "%~dp0"

echo.
echo Step 1: Adding files...
git add .

echo.
echo Step 2: Committing changes...
git commit -m "Initial commit: Minesweeper with System Monitor"

echo.
echo Step 3: Pushing to GitHub...
git push -u origin master

echo.
echo ========================================
echo   Done! Check your GitHub repository
echo ========================================
pause
