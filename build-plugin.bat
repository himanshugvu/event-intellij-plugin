@echo off
echo ========================================
echo Orchestrator IntelliJ Plugin Builder
echo ========================================
echo.

echo Checking for Gradle installation...
gradle --version >nul 2>&1
if errorlevel 1 (
    echo.
    echo Gradle is not installed or not in PATH.
    echo.
    echo To build the plugin, you need to:
    echo 1. Install Gradle from https://gradle.org/install/
    echo 2. Add Gradle to your PATH
    echo 3. Run this script again
    echo.
    echo Alternative: Use IntelliJ IDEA to build the plugin
    echo 1. Open IntelliJ IDEA
    echo 2. Open the orchestrator-intellij-plugin folder as a project
    echo 3. IntelliJ will automatically detect it as a Gradle project
    echo 4. Use Build -> Build Project or the Gradle tool window
    echo.
    pause
    exit /b 1
)

echo Gradle found! Building plugin...
echo.

gradle clean buildPlugin

if errorlevel 1 (
    echo.
    echo Build failed! Check the error messages above.
    echo.
    echo Common issues:
    echo - Make sure you have Java 17+ installed
    echo - Check that all dependencies are available
    echo.
    pause
    exit /b 1
)

echo.
echo ========================================
echo Build Successful!
echo ========================================
echo.
echo Plugin files are available in:
echo build/distributions/
echo.
echo To install the plugin in IntelliJ IDEA:
echo 1. Open IntelliJ IDEA
echo 2. Go to File -> Settings -> Plugins
echo 3. Click the gear icon -> Install Plugin from Disk
echo 4. Select the .zip file from build/distributions/
echo.
pause


