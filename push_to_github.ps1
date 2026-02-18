# Git Push Script for GitHub

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Pushing to GitHub" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Add files
Write-Host "Adding files..." -ForegroundColor Yellow
git add .

# Commit
Write-Host "Committing..." -ForegroundColor Yellow
git commit -m "Initial commit: Minesweeper with System Monitor"

# Push
Write-Host "Pushing to GitHub..." -ForegroundColor Yellow
git push -u origin master

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  Done! Check your repository" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
