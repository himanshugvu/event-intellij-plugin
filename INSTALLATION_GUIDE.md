# 🚀 Orchestrator IntelliJ Plugin - Installation Guide

## 📦 **Enhanced Plugin Features**

The Orchestrator IntelliJ Plugin now includes **New Project Wizard Integration**! You can create orchestrator projects directly from IntelliJ's New Project dialog.

### 🎯 **What's New:**
- **New Project Wizard**: Appears in File → New → Project
- **Project Template**: Shows as "Orchestrator Project" option
- **Professional UI**: Same interface as the context menu version
- **Auto-generation**: Creates complete project structure
- **Validation**: Comprehensive input validation

## 🔧 **Installation Steps**

### **Step 1: Build the Plugin**
```bash
cd orchestrator-intellij-plugin
gradle-8.5\bin\gradle.bat buildPlugin
```

### **Step 2: Install in IntelliJ IDEA**
1. **Open IntelliJ IDEA**
2. **Go to Plugins**:
   - File → Settings → Plugins (Windows/Linux)
   - IntelliJ IDEA → Preferences → Plugins (macOS)
3. **Install from disk**:
   - Click the gear icon ⚙️
   - Select "Install Plugin from Disk..."
   - Navigate to: `orchestrator-intellij-plugin/build/distributions/`
   - Choose: `orchestrator-intellij-plugin-1.0.0.zip`
4. **Restart IntelliJ** when prompted

## 🎯 **How to Use**

### **Method 1: New Project Wizard (Recommended)**
1. **File → New → Project**
2. **Select "Orchestrator Project"** from the project types
3. **Fill in the configuration form**:
   - Application Name
   - Database Type (MongoDB/PostgreSQL)
   - Domain Configuration (Kafka Consumer)
   - Interface Configuration (Kafka Producer)
   - Database Configuration
   - Server Configuration
4. **Click "Create"** to generate the project
5. **Project is automatically generated** in the selected directory

### **Method 2: Context Menu (Existing)**
1. **Right-click** on any project in Project Explorer
2. **Select "Generate Orchestrator Project"**
3. **Fill in the configuration form**
4. **Preview files** (optional)
5. **Choose download location**
6. **Generate** the complete project

### **Method 3: Tools Menu**
1. **Tools → Generate Orchestrator Project**
2. **Follow the same steps as Method 2**

## 📋 **Configuration Options**

### **Project Configuration**
- **Application Name**: Name of your orchestrator application
- **Database Type**: Choose between MongoDB or PostgreSQL

### **Domain Configuration (Consumer)**
- **Topic**: Kafka topic for consuming messages
- **Group ID**: Consumer group identifier
- **Bootstrap Servers**: Kafka broker addresses

### **Interface Configuration (Producer)**
- **Topic**: Kafka topic for producing messages
- **Bootstrap Servers**: Kafka broker addresses

### **Database Configuration**
- **Database URI**: Connection string for your database
- **Database Name**: Name of the database
- **Database Strategy**: Choose from:
  - **ATOMIC_OUTBOX**: Transactional outbox pattern
  - **AUDIT_PERSIST**: Defensive persistence pattern
  - **FAIL_SAFE**: Failure-only persistence pattern

### **Server Configuration**
- **Server Port**: Spring Boot application port

## 🎨 **Generated Project Structure**

```
your-project/
├── pom.xml                          # Maven dependencies
├── src/
│   └── main/
│       ├── java/
│       │   └── com/orchestrator/example/
│       │       └── {application-name}/
│       │           ├── {ApplicationName}OrchestratorApplication.java
│       │           └── transformer/
│       │               └── {ApplicationName}MessageTransformer.java
│       └── resources/
│           └── application.yml      # Configuration
└── README.md                        # Setup instructions
```

## ⚠️ **Requirements**

- **IntelliJ IDEA**: 2023.3.5+ (build 231-251.*)
- **Java**: 17 or later
- **Compatibility**: ✅ Compatible with your current version (IC-251.27812.49)

## 🔧 **Troubleshooting**

### **Plugin Not Appearing in New Project Wizard**
1. **Check plugin installation**: Ensure plugin is properly installed
2. **Restart IntelliJ**: Sometimes a restart is needed
3. **Check compatibility**: Verify IntelliJ version compatibility

### **Build Issues**
1. **Check Java version**: Ensure Java 17+ is installed
2. **Check Gradle**: Ensure Gradle is properly installed
3. **Clean build**: Try `gradle clean buildPlugin`

### **Generation Errors**
1. **Check validation**: Ensure all required fields are filled
2. **Check permissions**: Ensure write permissions to target directory
3. **Check logs**: View IntelliJ logs for detailed error messages

## 🎉 **Success!**

Once installed, you'll see "Orchestrator Project" as an option in the New Project wizard, making it incredibly easy to create orchestrator projects directly from IntelliJ IDEA's project creation flow!

### **Features Summary:**
- ✅ **Enhanced Colorful UI Design** - Beautiful blue-themed interface
- ✅ **Dark Mode Compatible** - Proper visibility in both light and dark themes
- ✅ **Interactive Database Strategy Descriptions** - Rich, colorful descriptions with emojis
- ✅ **Hover Effects on Buttons** - Professional button interactions
- ✅ **Preview Files Before Generation**
- ✅ **Comprehensive Validation**
- ✅ **Database Strategy Selection**
- ✅ **Auto-generated Project Structure**
- ✅ **Context Menu Integration**
- ✅ **Tools Menu Integration**
- ✅ **Proper Java Naming Conventions**
- ✅ **Correct YAML Configuration Structure**
- ✅ **Default Database Strategy Handling**

The plugin provides the exact same professional experience as the web version, but integrated directly into IntelliJ IDEA! 🚀

