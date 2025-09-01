# Event Adapter Project Initializer - IntelliJ Plugin

An IntelliJ IDEA plugin that generates Spring Boot event adapter projects with Kafka integration and database adapters.

## Features

- **Project Generation**: Generate complete Spring Boot orchestrator projects
- **Database Support**: Support for MongoDB and PostgreSQL adapters
- **Kafka Integration**: Configure consumer and producer topics
- **Database Strategies**: Multiple strategies (AtomicOutbox, DualPersist, FailSafe)
- **Custom Transformers**: Generate message transformer templates
- **Professional Structure**: Create proper Maven project structure

## Installation

### From Source
1. Clone this repository
2. Open IntelliJ IDEA
3. Create a new IntelliJ Platform Plugin project
4. Copy the source files from `src/main/java/`
5. Copy the plugin descriptor from `src/main/resources/META-INF/plugin.xml`
6. Build using IntelliJ's plugin development tools

### From JetBrains Marketplace
*Coming soon*

## Usage

### Method 1: New Project Wizard
1. Open IntelliJ IDEA
2. Go to **File > New > Project**
3. In the New Project dialog, look for "Event Adapter Project" in the left sidebar
4. Select "Event Adapter Project" and click "Next"
5. Fill in the configuration form:
   - **Application Name**: Name of your orchestrator application
   - **Database Type**: Choose between MongoDB or PostgreSQL
   - **Domain Configuration**: Kafka consumer settings (topic, group ID, bootstrap servers)
   - **Interface Configuration**: Kafka producer settings (topic, bootstrap servers)
   - **Database Configuration**: Database URI, name, and strategy
   - **Server Configuration**: Spring Boot server port
6. Click "Create" to generate the project

### Method 2: Context Menu (Existing Project)
1. Open IntelliJ IDEA
2. Right-click on your project in the Project Explorer
3. Select "Generate Event Adapter" from the context menu
4. Fill in the configuration form (same as above)
5. Click "OK" to generate the project

## Generated Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── orchestrator/
│   │           └── example/
│   │               └── {application-name}/
│   │                   ├── {ApplicationName}OrchestratorApplication.java
│   │                   └── transformer/
│   │                       └── {ApplicationName}MessageTransformer.java
│   └── resources/
│       └── application.yml
├── pom.xml
└── README.md
```

## Configuration Options

### Database Strategies

1. **AtomicOutbox**: 
   - Receive messages in batches
   - Bulk insert into DB
   - Commit to Kafka within the same transaction boundary
   - Transform event and send to Kafka asynchronously
   - Update DB with transformed payload and status = SUCCESS

2. **DualPersist**: 
   - Receive message, transform, and send to Kafka
   - On success: asynchronously save (source message, transformed message, status=SUCCESS)
   - On failure: synchronously save (source message, empty destination if transform fails, error code, error message, status=FAILED)

3. **FailSafe**: 
   - Receive message, transform, and send to Kafka
   - Persist only on failure (transformation or publish error)

## Development

### Building the Plugin

This project uses Gradle with the IntelliJ Platform Plugin for proper plugin development.

```bash
# Build the plugin
./gradlew buildPlugin

# Run in development mode
./gradlew runIde

# Clean build
./gradlew clean
```

The built plugin will be available in `build/distributions/` as a ZIP file.

### Running in Development Mode

```bash
./gradlew runIde
```

This will start IntelliJ IDEA with the plugin loaded for testing.

### Testing

```bash
./gradlew test
```

The plugin includes unit tests for the project generation functionality.

## Requirements

- IntelliJ IDEA 2023.3.5 or later
- Java 17 or later
- Gradle 8.0 or later

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions, please open an issue on GitHub or contact the development team.
