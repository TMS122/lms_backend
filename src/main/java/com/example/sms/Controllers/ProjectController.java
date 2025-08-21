package com.example.sms.Controllers;

import com.example.sms.Models.Project;
import com.example.sms.Services.ProjectService;
import com.example.sms.Services.ResponseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/projects")
@CrossOrigin("*")
public class ProjectController {
    @Autowired
    private ProjectService service;
    
    // Get all projects
    @GetMapping
    public Map<String, Object> getAllProjects() {
        try {
            List<Project> projects = service.getAllProjects();
            return ResponseService.createSuccessResponse("Projects retrieved successfully", projects);
        } catch (Exception e) {
            return ResponseService.createErrorResponse(e.getMessage());
        }
    }
    
    // Get a single project by ID
    @GetMapping("/{id}")
    public Map<String, Object> getProjectById(@PathVariable Integer id) {
        try {
            Optional<Project> project = service.getProjectById(id);
            return project.map(value -> ResponseService.createSuccessResponse("Project retrieved successfully", value))
                    .orElseGet(() -> ResponseService.createErrorResponse("Project not found"));
        } catch (Exception e) {
            return ResponseService.createErrorResponse(e.getMessage());
        }
    }
    
    // Create a new project
    @PostMapping
    public Map<String, Object> createProject(@RequestBody Project project) {
        try {
            Project newProject = service.addProject(project);
            return ResponseService.createSuccessResponse("Project created successfully", newProject);
        } catch (Exception e) {
            return ResponseService.createErrorResponse(e.getMessage());
        }
    }
    
    // Update an existing project
    @PutMapping("/{id}")
    public Map<String, Object> updateProject(@PathVariable Integer id, @RequestBody Project project) {
        try {
            Project updatedProject = service.updateProject(project, id);
            return ResponseService.createSuccessResponse("Project updated successfully", updatedProject);
        } catch (Exception e) {
            return ResponseService.createErrorResponse(e.getMessage());
        }
    }
@GetMapping("/in_progress")
public ResponseEntity<?> getProjectsByStatus() {
    try {
        // Assuming service.getByStatus() returns Optional<Project>
        List<Project> project = service.getInProgress();
        
        if (project != null) {
            return ResponseEntity.ok(
                ResponseService.createSuccessResponse(
                    "Project retrieved successfully", 
                    project
                )
            );
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ResponseService.createErrorResponse("Project not found")
            );
        }
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            ResponseService.createErrorResponse("Failed to retrieve project: " + e.getMessage())
        );
    }
}
}