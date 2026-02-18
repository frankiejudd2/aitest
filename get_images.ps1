$desktopPath = [Environment]::GetFolderPath("Desktop")
$files = Get-ChildItem -Path $desktopPath -Recurse -File -Include "*.jpg","*.jpeg","*.png","*.gif","*.bmp","*.webp","*.svg" 2>$null | Sort-Object Length -Descending | Select-Object -First 5
foreach ($file in $files) {
    $sizeMB = [math]::Round($file.Length/1MB,2)
    Write-Output "$($file.FullName) - $sizeMB MB"
}
