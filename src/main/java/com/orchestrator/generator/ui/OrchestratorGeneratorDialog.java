package com.orchestrator.generator.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.FormBuilder;
import com.intellij.util.ui.JBUI;
import com.orchestrator.generator.generator.ProjectGenerator;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class OrchestratorGeneratorDialog extends DialogWrapper {
    private final Project project;
    
    // Project Configuration
    private final JTextField applicationNameField;
    private final JComboBox<String> databaseTypeCombo;
    
    // Domain Configuration (Consumer)
    private final JTextField domainTopicField;
    private final JTextField domainGroupIdField;
    private final JTextField domainBootstrapServersField;
    
    // Interface Configuration (Producer)
    private final JTextField interfaceTopicField;
    private final JTextField interfaceBootstrapServersField;
    
    // Database Configuration
    private final JTextField databaseUriField;
    private final JTextField databaseNameField;
    private final JComboBox<String> databaseStrategyCombo;
    private final JTextArea strategyDescriptionArea;
    
    // Server Configuration
    private final JTextField serverPortField;
    
    // Preview and Generate buttons
    private final JButton previewButton;
    private final JButton generateButton;

    public OrchestratorGeneratorDialog(Project project) {
        super(project);
        this.project = project;
        
        // Initialize fields
        applicationNameField = new JTextField();
        databaseTypeCombo = new JComboBox<>(new String[]{"mongo", "postgres"});
        
        domainTopicField = new JTextField();
        domainGroupIdField = new JTextField();
        domainBootstrapServersField = new JTextField("localhost:9092");
        
        interfaceTopicField = new JTextField();
        interfaceBootstrapServersField = new JTextField("localhost:9092");
        
        databaseUriField = new JTextField();
        databaseNameField = new JTextField();
        databaseStrategyCombo = new JComboBox<>(new String[]{"ATOMIC_OUTBOX", "AUDIT_PERSIST", "FAIL_SAFE"});
        strategyDescriptionArea = new JTextArea();
        strategyDescriptionArea.setEditable(false);
        strategyDescriptionArea.setLineWrap(true);
        strategyDescriptionArea.setWrapStyleWord(true);
        strategyDescriptionArea.setRows(4);
        strategyDescriptionArea.setFont(new Font("Arial", Font.PLAIN, 11));
        // Use system colors for better dark mode support
        strategyDescriptionArea.setBackground(new Color(240, 242, 245));
        strategyDescriptionArea.setForeground(new Color(51, 51, 51));
        strategyDescriptionArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180), 1),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        
        serverPortField = new JTextField("8080");
        
        previewButton = new JButton("Preview Files");
        generateButton = new JButton("Generate & Download Project");
        
        // Style the buttons
        styleButton(previewButton, new Color(102, 126, 234)); // Purple-blue
        styleButton(generateButton, new Color(118, 75, 162)); // Purple
        
        setupStrategyDescription();
        setupButtonActions();
        
        init();
        setTitle("Event Adapter Generator");
        setSize(800, 700);
    }

    private void setupStrategyDescription() {
        databaseStrategyCombo.addActionListener(e -> updateStrategyDescription());
        updateStrategyDescription();
    }

    private void updateStrategyDescription() {
        String selected = (String) databaseStrategyCombo.getSelectedItem();
        String description = "";
        
        switch (selected) {
            case "ATOMIC_OUTBOX":
                description = "🔄 TRANSACTIONAL OUTBOX PATTERN\n\n" +
                             "• Receive messages in batches\n" +
                             "• Bulk insert into database\n" +
                             "• Commit to Kafka within same transaction\n" +
                             "• Transform and send asynchronously\n" +
                             "• Update DB with success status\n\n" +
                             "Best for: High consistency requirements";
                break;
            case "AUDIT_PERSIST":
                description = "📊 DEFENSIVE PERSISTENCE PATTERN\n\n" +
                             "• Receive, transform, and send immediately\n" +
                             "• On SUCCESS: Async save (source + transformed)\n" +
                             "• On FAILURE: Sync save (source + error details)\n" +
                             "• Complete audit trail maintained\n\n" +
                             "Best for: Audit and compliance requirements";
                break;
            case "FAIL_SAFE":
                description = "🛡️ FAILURE-ONLY PERSISTENCE PATTERN\n\n" +
                             "• Receive message and transform\n" +
                             "• Send to Kafka immediately\n" +
                             "• Persist ONLY on failures\n" +
                             "• Minimal database overhead\n\n" +
                             "Best for: High performance, low storage";
                break;
        }
        
        strategyDescriptionArea.setText(description);
    }

    private void setupButtonActions() {
        previewButton.addActionListener(e -> showPreview());
        generateButton.addActionListener(e -> generateProject());
    }

    private void showPreview() {
        if (!validateInput()) return;
        
        Map<String, Object> config = collectConfig();
        ProjectGenerator generator = new ProjectGenerator(project, config);
        
        PreviewDialog previewDialog = new PreviewDialog(project, generator);
        previewDialog.show();
    }

    private void generateProject() {
        if (!validateInput()) return;
        
        Map<String, Object> config = collectConfig();
        ProjectGenerator generator = new ProjectGenerator(project, config);
        
        // Show file chooser for download location
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Event Adapter Project");
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fileChooser.setSelectedFile(new File(applicationNameField.getText()));
        
        int result = fileChooser.showSaveDialog(this.getContentPane());
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedDir = fileChooser.getSelectedFile();
            generator.generateToDirectory(selectedDir);
            
            JOptionPane.showMessageDialog(
                this.getContentPane(),
                "Project generated successfully!\nLocation: " + selectedDir.getAbsolutePath(),
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );
            
            close(OK_EXIT_CODE);
        }
    }

    public boolean validateInput() {
        if (applicationNameField.getText().trim().isEmpty()) {
            showError("Application name is required");
            return false;
        }
        if (domainTopicField.getText().trim().isEmpty()) {
            showError("Domain topic is required");
            return false;
        }
        if (domainGroupIdField.getText().trim().isEmpty()) {
            showError("Domain group ID is required");
            return false;
        }
        if (domainBootstrapServersField.getText().trim().isEmpty()) {
            showError("Domain bootstrap servers is required");
            return false;
        }
        if (interfaceTopicField.getText().trim().isEmpty()) {
            showError("Interface topic is required");
            return false;
        }
        if (interfaceBootstrapServersField.getText().trim().isEmpty()) {
            showError("Interface bootstrap servers is required");
            return false;
        }
        if (databaseUriField.getText().trim().isEmpty()) {
            showError("Database URI is required");
            return false;
        }
        if (databaseNameField.getText().trim().isEmpty()) {
            showError("Database name is required");
            return false;
        }
        return true;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this.getContentPane(),
            message,
            "Validation Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    private Map<String, Object> collectConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("applicationName", applicationNameField.getText().trim());
        config.put("databaseType", databaseTypeCombo.getSelectedItem());
        config.put("domainTopic", domainTopicField.getText().trim());
        config.put("domainGroupId", domainGroupIdField.getText().trim());
        config.put("domainBootstrapServers", domainBootstrapServersField.getText().trim());
        config.put("interfaceTopic", interfaceTopicField.getText().trim());
        config.put("interfaceBootstrapServers", interfaceBootstrapServersField.getText().trim());
        config.put("databaseUri", databaseUriField.getText().trim());
        config.put("databaseName", databaseNameField.getText().trim());
        config.put("databaseStrategy", databaseStrategyCombo.getSelectedItem());
        config.put("serverPort", serverPortField.getText().trim());
        return config;
    }

    @Override
    protected JComponent createCenterPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(JBUI.Borders.empty(15));
        mainPanel.setBackground(new Color(50, 50, 50)); // Dark background to match theme
        
        // Create scrollable content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(50, 50, 50)); // Dark background to match theme
        
        // Project Configuration Section
        JPanel projectSection = createSection("Project Configuration", createProjectPanel());
        contentPanel.add(projectSection);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Domain Configuration Section
        JPanel domainSection = createSection("Domain Configuration (Consumer)", createDomainPanel());
        contentPanel.add(domainSection);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Interface Configuration Section
        JPanel interfaceSection = createSection("Interface Configuration (Producer)", createInterfacePanel());
        contentPanel.add(interfaceSection);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Database Configuration Section
        JPanel databaseSection = createSection("Database Configuration", createDatabasePanel());
        contentPanel.add(databaseSection);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Server Configuration Section
        JPanel serverSection = createSection("Server Configuration", createServerPanel());
        contentPanel.add(serverSection);
        contentPanel.add(Box.createVerticalStrut(20));
        
        // Buttons Panel
        JPanel buttonPanel = createButtonPanel();
        contentPanel.add(buttonPanel);
        
        // Add scroll pane
        JBScrollPane scrollPane = new JBScrollPane(contentPanel);
        scrollPane.setPreferredSize(new Dimension(750, 600));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        return mainPanel;
    }

    private JPanel createSection(String title, JPanel content) {
        JPanel section = new JPanel(new BorderLayout());
        
        // Enhanced border with gradient-like appearance
        Border border = BorderFactory.createTitledBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(102, 126, 234), 2), // Purple-blue border
                BorderFactory.createEmptyBorder(2, 2, 2, 2)
            ),
            title,
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 13),
            new Color(102, 126, 234) // Purple-blue color for title
        );
        
        section.setBorder(border);
        section.setBackground(new Color(60, 60, 60)); // Dark gray background to match dark theme
        section.add(content, BorderLayout.CENTER);
        return section;
    }

    private JPanel createProjectPanel() {
        return FormBuilder.createFormBuilder()
                .addLabeledComponent("Application Name *:", applicationNameField)
                .addLabeledComponent("Database Type *:", databaseTypeCombo)
                .getPanel();
    }

    private JPanel createDomainPanel() {
        return FormBuilder.createFormBuilder()
                .addLabeledComponent("Topic *:", domainTopicField)
                .addLabeledComponent("Group ID *:", domainGroupIdField)
                .addLabeledComponent("Bootstrap Servers *:", domainBootstrapServersField)
                .getPanel();
    }

    private JPanel createInterfacePanel() {
        return FormBuilder.createFormBuilder()
                .addLabeledComponent("Topic *:", interfaceTopicField)
                .addLabeledComponent("Bootstrap Servers *:", interfaceBootstrapServersField)
                .getPanel();
    }

    private JPanel createDatabasePanel() {
        JPanel strategyPanel = new JPanel(new BorderLayout(5, 5));
        
        // Create a label for the strategy description
        JLabel strategyLabel = new JLabel("Strategy Description:");
        strategyLabel.setFont(new Font("Arial", Font.BOLD, 11));
        strategyLabel.setForeground(new Color(51, 51, 51));
        
        // Create a panel for the strategy combo and description
        JPanel strategyContentPanel = new JPanel(new BorderLayout(5, 5));
        strategyContentPanel.add(databaseStrategyCombo, BorderLayout.NORTH);
        strategyContentPanel.add(strategyLabel, BorderLayout.CENTER);
        strategyContentPanel.add(new JBScrollPane(strategyDescriptionArea), BorderLayout.SOUTH);
        
        // Add some padding around the strategy description
        JPanel strategyWrapper = new JPanel(new BorderLayout());
        strategyWrapper.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        strategyWrapper.add(strategyContentPanel, BorderLayout.CENTER);
        
        return FormBuilder.createFormBuilder()
                .addLabeledComponent("Database URI *:", databaseUriField)
                .addLabeledComponent("Database Name *:", databaseNameField)
                .addLabeledComponent("Database Strategy *:", strategyWrapper)
                .getPanel();
    }

    private JPanel createServerPanel() {
        return FormBuilder.createFormBuilder()
                .addLabeledComponent("Server Port:", serverPortField)
                .getPanel();
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(50, 50, 50)); // Dark background to match theme
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        buttonPanel.add(previewButton);
        buttonPanel.add(generateButton);
        return buttonPanel;
    }

    @Override
    protected ValidationInfo doValidate() {
        return null; // We handle validation in button actions
    }

    @Override
    protected void doOKAction() {
        // For New Project wizard, generate the project when OK is clicked
        if (project == null) {
            // This is being called from New Project wizard, so generate the project
            generateProject();
        }
        // For existing projects, let the button listeners handle it
    }
    
    public Map<String, Object> getConfiguration() {
        return collectConfig();
    }
    
    private void styleButton(JButton button, Color backgroundColor) {
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add subtle hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(backgroundColor);
            }
        });
    }
}
