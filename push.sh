#!/bin/bash
# Git Push Script

echo "Adding files..."
git add -A

echo "Committing..."
git commit -m "Initial commit: Minesweeper with System Monitor"

echo "Pushing to GitHub..."
git push -u origin master

echo "Done!"
