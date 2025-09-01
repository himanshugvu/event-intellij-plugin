package com.orchestrator.generator;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManagerListener;
import org.jetbrains.annotations.NotNull;

public class OrchestratorGeneratorService implements ProjectManagerListener {
    
    @Override
    public void projectOpened(@NotNull Project project) {
        // Initialize the service when a project is opened
    }
    
    @Override
    public void projectClosed(@NotNull Project project) {
        // Clean up when a project is closed
    }
}


