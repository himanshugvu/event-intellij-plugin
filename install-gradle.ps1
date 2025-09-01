# PowerShell script to install Gradle locally
Write-Host "Installing Gradle for Orchestrator Plugin Build..." -ForegroundColor Green

# Create gradle directory if it doesn't exist
$gradleDir = "gradle"
if (!(Test-Path $gradleDir)) {
    New-Item -ItemType Directory -Path $gradleDir
}

# Download Gradle
$gradleVersion = "8.5"
$gradleUrl = "https://services.gradle.org/distributions/gradle-$gradleVersion-bin.zip"
$gradleZip = "gradle-$gradleVersion-bin.zip"

Write-Host "Downloading Gradle $gradleVersion..." -ForegroundColor Yellow
Invoke-WebRequest -Uri $gradleUrl -OutFile $gradleZip

# Extract Gradle
Write-Host "Extracting Gradle..." -ForegroundColor Yellow
Expand-Archive -Path $gradleZip -DestinationPath "." -Force

# Set up environment for this session
$gradleHome = (Get-Location).Path + "\gradle-$gradleVersion"
$env:PATH = "$gradleHome\bin;$env:PATH"

Write-Host "Gradle installed at: $gradleHome" -ForegroundColor Green
Write-Host "Building plugin..." -ForegroundColor Yellow

# Build the plugin
& "$gradleHome\bin\gradle.bat" buildPlugin

if ($LASTEXITCODE -eq 0) {
    Write-Host "Plugin built successfully!" -ForegroundColor Green
    Write-Host "Plugin files are available in: build/distributions/" -ForegroundColor Cyan
} else {
    Write-Host "Build failed. Check the error messages above." -ForegroundColor Red
}

# Clean up
Remove-Item $gradleZip -Force
