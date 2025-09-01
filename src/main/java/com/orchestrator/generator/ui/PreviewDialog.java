package com.orchestrator.generator.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.orchestrator.generator.generator.ProjectGenerator;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.Map;

public class PreviewDialog extends DialogWrapper {
    private final Project project;
    private final ProjectGenerator generator;
    private final JTextArea previewArea;

    public PreviewDialog(Project project, ProjectGenerator generator) {
        super(project);
        this.project = project;
        this.generator = generator;
        
        previewArea = new JTextArea();
        previewArea.setEditable(false);
        previewArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        previewArea.setBackground(new Color(248, 249, 250));
        
        init();
        setTitle("Preview Generated Files");
        setSize(900, 700);
        
        loadPreview();
    }

    private void loadPreview() {
        StringBuilder preview = new StringBuilder();
        preview.append("Generated Project Files Preview\n");
        preview.append("================================\n\n");
        
        try {
            Map<String, String> files = generator.generatePreview();
            
            for (Map.Entry<String, String> entry : files.entrySet()) {
                preview.append("File: ").append(entry.getKey()).append("\n");
                preview.append("-".repeat(50)).append("\n");
                preview.append(entry.getValue()).append("\n\n");
            }
        } catch (Exception e) {
            preview.append("Error generating preview: ").append(e.getMessage());
        }
        
        previewArea.setText(preview.toString());
        previewArea.setCaretPosition(0);
    }

    @Override
    protected JComponent createCenterPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(JBUI.Borders.empty(10));
        
        // Header
        JLabel headerLabel = new JLabel("Preview of Generated Files");
        headerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        headerLabel.setBorder(JBUI.Borders.empty(0, 0, 10, 0));
        mainPanel.add(headerLabel, BorderLayout.NORTH);
        
        // Preview content
        JBScrollPane scrollPane = new JBScrollPane(previewArea);
        scrollPane.setPreferredSize(new Dimension(850, 600));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        return mainPanel;
    }

    @Override
    protected void doOKAction() {
        close(OK_EXIT_CODE);
    }
}


