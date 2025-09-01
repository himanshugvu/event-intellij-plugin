package com.orchestrator.generator.generator;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiFileFactory;
import com.intellij.psi.PsiManager;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class ProjectGenerator {
    
    private final Project project;
    private final Map<String, Object> config;
    
    public ProjectGenerator(Project project, Map<String, Object> config) {
        this.project = project; // Can be null for standalone generation
        this.config = config;
    }
    
    public void generate() {
        // Legacy method - kept for backward compatibility
        generateToDirectory(new File(System.getProperty("user.home"), "orchestrator-project"));
    }

    public void generateToDirectory(File targetDir) {
        try {
            String applicationName = (String) config.get("applicationName");
            String packageName = applicationName.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
            
            // Create project directory
            File projectDir = new File(targetDir, applicationName);
            if (!projectDir.exists()) {
                projectDir.mkdirs();
            }
            
            // Generate files
            Map<String, String> files = generateAllFiles();
            
            for (Map.Entry<String, String> entry : files.entrySet()) {
                String filePath = entry.getKey();
                String content = entry.getValue();
                
                File file = new File(projectDir, filePath);
                file.getParentFile().mkdirs();
                
                try (FileWriter writer = new FileWriter(file)) {
                    writer.write(content);
                }
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate project", e);
        }
    }

    public Map<String, String> generatePreview() {
        return generateAllFiles();
    }

    private Map<String, String> generateAllFiles() {
        Map<String, String> files = new HashMap<>();
        
        String applicationName = (String) config.get("applicationName");
        String packageName = applicationName.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
        
        files.put("pom.xml", generatePomXmlContent());
        files.put("src/main/resources/application.yml", generateApplicationYmlContent());
        files.put("src/main/java/com/orchestrator/example/" + packageName + "/" + 
                  capitalizeFirstLetter(applicationName.replaceAll("[^a-zA-Z0-9]", "")) + "OrchestratorApplication.java", 
                  generateMainApplicationContent(applicationName));
        files.put("src/main/java/com/orchestrator/example/" + packageName + "/transformer/" + 
                  capitalizeFirstLetter(applicationName.replaceAll("[^a-zA-Z0-9]", "")) + "MessageTransformer.java", 
                  generateMessageTransformerContent(applicationName));
        files.put("README.md", generateReadmeContent(applicationName, (String) config.get("databaseType")));
        
        return files;
    }
    
    private PsiDirectory createProjectStructure(String applicationName) {
        // Create the main project directory structure
        if (project == null) {
            throw new UnsupportedOperationException("Project structure creation requires a valid project context");
        }
        VirtualFile projectBaseDir = project.getBaseDir();
        PsiManager psiManager = PsiManager.getInstance(project);
        
        // Create src/main/java structure
        VirtualFile srcDir = createDirectory(projectBaseDir, "src");
        VirtualFile mainDir = createDirectory(srcDir, "main");
        VirtualFile javaDir = createDirectory(mainDir, "java");
        
        // Create package structure
        String packagePath = "com/orchestrator/example/" + applicationName.toLowerCase().replaceAll("[^a-z0-9-]", "");
        String[] packageParts = packagePath.split("/");
        VirtualFile currentDir = javaDir;
        
        for (String part : packageParts) {
            currentDir = createDirectory(currentDir, part);
        }
        
        // Create transformer package
        createDirectory(currentDir, "transformer");
        
        // Create resources directory
        VirtualFile resourcesDir = createDirectory(mainDir, "resources");
        
        return psiManager.findDirectory(currentDir);
    }
    
    private VirtualFile createDirectory(VirtualFile parent, String name) {
        VirtualFile dir = parent.findChild(name);
        if (dir == null) {
            try {
                dir = parent.createChildDirectory(null, name);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return dir;
    }
    
    private void generatePomXml(PsiDirectory projectDir) {
        String pomContent = generatePomXmlContent();
        createFile(projectDir, "pom.xml", pomContent);
    }
    
    private void generateApplicationYml(PsiDirectory projectDir) {
        String ymlContent = generateApplicationYmlContent();
        // Find resources directory and create application.yml
        VirtualFile resourcesDir = projectDir.getVirtualFile().getParent().getParent().findChild("resources");
        if (resourcesDir != null) {
            PsiDirectory resourcesPsiDir = PsiManager.getInstance(project).findDirectory(resourcesDir);
            if (resourcesPsiDir != null) {
                createFile(resourcesPsiDir, "application.yml", ymlContent);
            }
        }
    }
    
    private void generateMainApplication(PsiDirectory projectDir, String applicationName) {
        String javaContent = generateMainApplicationContent(applicationName);
        createFile(projectDir, applicationName.replaceAll("[^a-zA-Z0-9]", "") + "OrchestratorApplication.java", javaContent);
    }
    
    private void generateMessageTransformer(PsiDirectory projectDir, String applicationName) {
        String javaContent = generateMessageTransformerContent(applicationName);
        // Find transformer directory
        VirtualFile transformerDir = projectDir.getVirtualFile().findChild("transformer");
        if (transformerDir != null) {
            PsiDirectory transformerPsiDir = PsiManager.getInstance(project).findDirectory(transformerDir);
            if (transformerPsiDir != null) {
                createFile(transformerPsiDir, applicationName.replaceAll("[^a-zA-Z0-9]", "") + "MessageTransformer.java", javaContent);
            }
        }
    }
    
    private void generateReadme(PsiDirectory projectDir, String applicationName, String databaseType) {
        String readmeContent = generateReadmeContent(applicationName, databaseType);
        createFile(projectDir, "README.md", readmeContent);
    }
    
    private void createFile(PsiDirectory directory, String fileName, String content) {
        PsiFileFactory factory = PsiFileFactory.getInstance(project);
        PsiFile file = factory.createFileFromText(fileName, content);
        directory.add(file);
    }
    
    private String generatePomXmlContent() {
        String applicationName = (String) config.get("applicationName");
        String databaseType = (String) config.get("databaseType");
        String artifactId = applicationName.toLowerCase().replaceAll("[^a-z0-9-]", "-");
        String className = applicationName.replaceAll("[^a-zA-Z0-9]", "") + "OrchestratorApplication";
        
        return String.format(""" 
            <?xml version="1.0" encoding="UTF-8"?>
            <project xmlns="http://maven.apache.org/POM/4.0.0"
                     xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                     xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
                     http://maven.apache.org/xsd/maven-4.0.0.xsd">
                <modelVersion>4.0.0</modelVersion>
                
                <parent>
                    <groupId>org.springframework.boot</groupId>
                    <artifactId>spring-boot-starter-parent</artifactId>
                    <version>3.3.5</version>
                    <relativePath/>
                </parent>
                
                <groupId>com.orchestrator.example</groupId>
                <artifactId>%s</artifactId>
                <version>1.0.0</version>
                <packaging>jar</packaging>
                <name>%s</name>
                <description>Generated orchestrator application using orchestrator-core-adapter and orchestrator-%s-adapter</description>
                
                <properties>
                    <java.version>21</java.version>
                    <db.type>%s</db.type>
                </properties>
                
                <dependencies>
                    <dependency>
                        <groupId>com.orchestrator</groupId>
                        <artifactId>orchestrator-core-adapter</artifactId>
                        <version>1.0.0</version>
                    </dependency>
                    <dependency>
                        <groupId>com.orchestrator</groupId>
                        <artifactId>orchestrator-${db.type}-adapter</artifactId>
                        <version>1.0.0</version>
                    </dependency>
                    <dependency>
                        <groupId>org.springframework.boot</groupId>
                        <artifactId>spring-boot-starter-test</artifactId>
                        <scope>test</scope>
                    </dependency>
                </dependencies>
                
                <build>
                    <plugins>
                        <plugin>
                            <groupId>org.springframework.boot</groupId>
                            <artifactId>spring-boot-maven-plugin</artifactId>
                            <version>3.3.5</version>
                            <configuration>
                                <mainClass>com.orchestrator.example.%s.%s</mainClass>
                            </configuration>
                        </plugin>
                        <plugin>
                            <groupId>org.apache.maven.plugins</groupId>
                            <artifactId>maven-compiler-plugin</artifactId>
                            <version>3.12.1</version>
                            <configuration>
                                <source>${java.version}</source>
                                <target>${java.version}</target>
                                <parameters>true</parameters>
                            </configuration>
                        </plugin>
                    </plugins>
                </build>
            </project>
            """, artifactId, applicationName, databaseType, databaseType, artifactId.replace("-", ""), className);
    }
    
    private String generateApplicationYmlContent() {
        String databaseStrategy = (String) config.get("databaseStrategy");
        if (databaseStrategy == null || databaseStrategy.isEmpty()) {
            databaseStrategy = "ATOMIC_OUTBOX"; // Default strategy
        }
        
        return String.format("""
            orchestrator:
              consumer:
                topic: %s
                group-id: %s
                bootstrap-servers: %s
              producer:
                topic: %s
                bootstrap-servers: %s
              database:
                strategy: %s
            spring:
              data:
                %s:
                  %s
              application:
                name: %s
              server:
                port: %s
            """,
            config.get("domainTopic"),
            config.get("domainGroupId"),
            config.get("domainBootstrapServers"),
            config.get("interfaceTopic"),
            config.get("interfaceBootstrapServers"),
            databaseStrategy,
            "mongo".equals(config.get("databaseType")) ? "mongodb" : "jpa",
            "mongo".equals(config.get("databaseType")) ? 
                String.format("uri: %s\ndatabase: %s", config.get("databaseUri"), config.get("databaseName")) :
                String.format("url: %s\nhibernate:\n  ddl-auto: update\nshow-sql: true", config.get("databaseUri")),
            config.get("applicationName"),
            config.get("serverPort")
        );
    }
    
    private String generateMainApplicationContent(String applicationName) {
        String className = capitalizeFirstLetter(applicationName.replaceAll("[^a-zA-Z0-9]", "")) + "OrchestratorApplication";
        String packageName = applicationName.toLowerCase().replaceAll("[^a-z0-9-]", "");
        
        return String.format("""
            package com.orchestrator.example.%s;
            
            import org.springframework.boot.SpringApplication;
            import org.springframework.boot.autoconfigure.SpringBootApplication;
            
            @SpringBootApplication
            public class %s {
                
                public static void main(String[] args) {
                    SpringApplication.run(%s.class, args);
                }
            }
            """, packageName.replace("-", ""), className, className);
    }
    
    private String generateMessageTransformerContent(String applicationName) {
        String className = capitalizeFirstLetter(applicationName.replaceAll("[^a-zA-Z0-9]", "")) + "MessageTransformer";
        String packageName = applicationName.toLowerCase().replaceAll("[^a-z0-9-]", "");
        
        return String.format("""
            package com.orchestrator.example.%s.transformer;
            
            import com.orchestrator.core.transformer.MessageTransformer;
            import org.slf4j.Logger;
            import org.slf4j.LoggerFactory;
            import org.springframework.stereotype.Component;
            
            @Component
            public class %s implements MessageTransformer {
                
                private static final Logger logger = LoggerFactory.getLogger(%s.class);
                
                @Override
                public String transform(String input) {
                    logger.debug("Transforming %s message: {}", input);
                    
                    // TODO: Implement your custom transformation logic here
                    // This is a placeholder implementation - replace with your business logic
                    
                    String transformed = String.format(\"\"\"
                        {
                            "processed": true,
                            "original_message": %%s,
                            "processed_at": %%d,
                            "processor": "%s",
                            "version": "1.0.0",
                            "metadata": {
                                "custom_field": "custom_value",
                                "business_logic": "implement_here"
                            }
                        }
                        \"\"\", input, System.currentTimeMillis());
                    
                    logger.debug("%s transformation completed");
                    return transformed;
                }
            }
            """, packageName.replace("-", ""), className, className, applicationName, applicationName.toLowerCase(), applicationName);
    }
    
    private String generateReadmeContent(String applicationName, String databaseType) {
        return String.format("""
            # %s
            
            This is a generated orchestrator application using the orchestrator-core-adapter and orchestrator-%s-adapter.
            
            ## Features
            
            - Kafka consumer and producer configuration
            - %s database integration
            - Custom message transformation logic
            - Spring Boot 3.3.5 with Java 21
            - Database Strategy: %s
            
            ## Configuration
            
            The application is configured via `application.yml` with the following settings:
            
            - **Domain Topic**: %s
            - **Interface Topic**: %s
            - **Database**: %s
            - **Database Strategy**: %s
            
            ## Running the Application
            
            1. Ensure you have Java 21 installed
            2. Make sure Kafka is running on %s
            3. Ensure %s is running
            4. Run: `mvn spring-boot:run`
            
            ## Customization
            
            Edit the `%sMessageTransformer.java` file to implement your custom business logic for message transformation.
            
            ## Dependencies
            
            - orchestrator-core-adapter (1.0.0)
            - orchestrator-%s-adapter (1.0.0)
            - Spring Boot 3.3.5
            """,
            applicationName,
            databaseType,
            "mongo".equals(databaseType) ? "MongoDB" : "PostgreSQL",
            config.get("databaseStrategy"),
            config.get("domainTopic"),
            config.get("interfaceTopic"),
            "mongo".equals(databaseType) ? "MongoDB" : "PostgreSQL",
            config.get("databaseStrategy"),
            config.get("domainBootstrapServers"),
            "mongo".equals(databaseType) ? "MongoDB" : "PostgreSQL",
            capitalizeFirstLetter(applicationName.replaceAll("[^a-zA-Z0-9]", "")),
            databaseType
        );
    }
    
    private String capitalizeFirstLetter(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
