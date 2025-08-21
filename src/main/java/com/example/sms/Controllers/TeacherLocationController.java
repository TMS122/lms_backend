package com.example.sms.Controllers;

import com.example.sms.Models.TeacherLocation;
import com.example.sms.Services.ResponseService;
import com.example.sms.Services.TeacherLocationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/teacher-locations")
public class TeacherLocationController {

    @Autowired
    private TeacherLocationService teacherLocationService;

    @GetMapping
    public ResponseEntity<?> getAllTeacherLocations() {
        try {
            List<TeacherLocation> teacherLocations = teacherLocationService.getAll();
            if (teacherLocations.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body(ResponseService.createSuccessResponse("No teacher locations found", null));
            }
            return ResponseEntity.ok(
                    ResponseService.createSuccessResponse("Teacher locations retrieved successfully", teacherLocations)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to retrieve teacher locations"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTeacherLocationById(@PathVariable @NotNull Integer id) {
        try {
            if (id <= 0) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("ID must be positive"));
            }

            TeacherLocation teacherLocation = teacherLocationService.getById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Teacher location not found with ID: " + id));
            
            return ResponseEntity.ok(
                    ResponseService.createSuccessResponse("Teacher location retrieved successfully", teacherLocation)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to retrieve teacher location: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createTeacherLocation(@RequestBody TeacherLocation teacherLocationInput) {
        try {
            if (teacherLocationInput.getLocation() == null || teacherLocationInput.getTeacher() == null) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("Both location and teacher must be provided"));
            }

            TeacherLocation createdTeacherLocation = teacherLocationService.add(teacherLocationInput);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ResponseService.createSuccessResponse("Teacher location created successfully", createdTeacherLocation));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to create teacher location: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTeacherLocation(
            @PathVariable @NotNull Integer id,
            @RequestBody @Valid TeacherLocation updatedTeacherLocation) {
        try {
            if (id <= 0) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("ID must be positive"));
            }

            TeacherLocation result = teacherLocationService.edit(id, updatedTeacherLocation);
            if (result == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ResponseService.createErrorResponse("Teacher location not found with ID: " + id));
            }
            return ResponseEntity.ok(
                    ResponseService.createSuccessResponse("Teacher location updated successfully", result)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to update teacher location: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTeacherLocation(@PathVariable @NotNull Integer id) {
        try {
            if (id <= 0) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("ID must be positive"));
            }

            boolean deleted = teacherLocationService.delete(id);
            if (!deleted) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ResponseService.createErrorResponse("Teacher location not found with ID: " + id));
            }
            return ResponseEntity.ok(
                    ResponseService.createSuccessResponse("Teacher location deleted successfully", null)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to delete teacher location: " + e.getMessage()));
        }
    }
}