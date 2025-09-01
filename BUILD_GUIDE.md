# Building the Orchestrator IntelliJ Plugin

This guide provides multiple ways to build the IntelliJ plugin.

## Prerequisites

- Java 17 or later
- IntelliJ IDEA 2023.3.5 or later (for testing)

## Method 1: Using Gradle (Recommended)

### Option A: System Gradle
If you have Gradle installed globally:

```bash
cd orchestrator-intellij-plugin
gradle buildPlugin
```

### Option B: Gradle Wrapper
If you have the Gradle wrapper:

```bash
cd orchestrator-intellij-plugin
./gradlew buildPlugin
```

### Option C: Windows Batch Script
Run the provided batch script:

```bash
cd orchestrator-intellij-plugin
build-plugin.bat
```

## Method 2: Using IntelliJ IDEA (Easiest)

1. **Open IntelliJ IDEA**
2. **Open the plugin project**:
   - File → Open
   - Navigate to `orchestrator-intellij-plugin` folder
   - Select the folder and click "OK"
3. **Wait for project indexing**:
   - IntelliJ will detect it as a Gradle project
   - Wait for dependencies to download
4. **Build the plugin**:
   - Method A: Build → Build Project
   - Method B: View → Tool Windows → Gradle → Tasks → build → buildPlugin
   - Method C: Use the Gradle tool window on the right side

## Method 3: Manual Installation (For Development)

If you want to test the plugin during development:

1. **Open IntelliJ IDEA**
2. **Open the plugin project** (as in Method 2)
3. **Run the plugin**:
   - Run → Run... → Select "Run Plugin"
   - Or use the Gradle task: `runIde`
4. **This will start a new IntelliJ instance with your plugin loaded**

## Build Output

After successful build, the plugin will be available in:
```
build/distributions/orchestrator-intellij-plugin-1.0.0.zip
```

## Installing the Plugin

1. **Open IntelliJ IDEA**
2. **Go to Plugins**:
   - File → Settings → Plugins (Windows/Linux)
   - IntelliJ IDEA → Preferences → Plugins (macOS)
3. **Install from disk**:
   - Click the gear icon ⚙️
   - Select "Install Plugin from Disk..."
   - Choose the `.zip` file from `build/distributions/`
4. **Restart IntelliJ** when prompted

## Troubleshooting

### Common Issues

1. **Gradle not found**:
   - Install Gradle: https://gradle.org/install/
   - Add to PATH environment variable

2. **Java version issues**:
   - Ensure Java 17+ is installed
   - Set JAVA_HOME environment variable

3. **Build failures**:
   - Check the error messages in the build output
   - Ensure all dependencies are available
   - Try cleaning and rebuilding: `gradle clean buildPlugin`

4. **Plugin not working**:
   - Check IntelliJ version compatibility
   - Ensure the plugin is properly installed
   - Check the IntelliJ logs for errors

### Getting Help

If you encounter issues:

1. Check the build output for specific error messages
2. Ensure all prerequisites are met
3. Try the IntelliJ IDEA method (Method 2) as it's the most reliable
4. Check the plugin logs in IntelliJ: Help → Show Log in Explorer

## Development Workflow

For ongoing development:

1. **Use Method 3** (Manual Installation) for testing
2. **Make changes** to the source code
3. **Rebuild** the plugin
4. **Test** in the new IntelliJ instance
5. **Repeat** as needed

## Plugin Features

Once installed, the plugin provides:

- **Context Menu**: Right-click in Project Explorer → "Generate Orchestrator Project"
- **Professional UI**: Same interface as the web version
- **Preview Files**: See generated content before downloading
- **File Chooser**: Choose where to save the generated project
- **Validation**: Comprehensive input validation
- **Database Strategies**: Interactive strategy selection with descriptions


