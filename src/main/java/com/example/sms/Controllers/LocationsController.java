package com.example.sms.Controllers;

import com.example.sms.Models.Locations;
import com.example.sms.Services.LocationsService;
import com.example.sms.Services.ResponseService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/locations")
public class LocationsController {

    @Autowired
    private LocationsService locationsService;

    @GetMapping
    public ResponseEntity<?> getAllLocations() {
        try {
            List<Locations> locations = locationsService.getAllLocations();
            if (locations.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body(ResponseService.createSuccessResponse("No locations found", null));
            }
            return ResponseEntity.ok(
                    ResponseService.createSuccessResponse("Locations retrieved successfully", locations)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to retrieve locations"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getLocationById(@PathVariable @NotNull Integer id) {
        try {
            if (id <= 0) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("ID must be positive"));
            }

            Locations location = locationsService.getLocationById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Location not found with ID: " + id));
            
            return ResponseEntity.ok(
                    ResponseService.createSuccessResponse("Location retrieved successfully", location)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to retrieve location: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createLocation(@RequestBody @Valid Locations locationInput) {
        try {
            if (locationInput.getLocationName() == null || locationInput.getLocationName().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("Location name is required"));
            }

            Locations createdLocation = locationsService.addLocation(locationInput);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ResponseService.createSuccessResponse("Location created successfully", createdLocation));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to create location: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateLocation(
            @PathVariable @NotNull Integer id,
            @RequestBody @Valid Locations updatedLocation) {
        try {
            if (id <= 0) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("ID must be positive"));
            }

            Locations result = locationsService.updateLocation(id, updatedLocation);
            if (result == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ResponseService.createErrorResponse("Location not found with ID: " + id));
            }
            return ResponseEntity.ok(
                    ResponseService.createSuccessResponse("Location updated successfully", result)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to update location: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLocation(@PathVariable @NotNull Integer id) {
        try {
            if (id <= 0) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("ID must be positive"));
            }

            boolean deleted = locationsService.deleteLocation(id);
            if (!deleted) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ResponseService.createErrorResponse("Location not found with ID: " + id));
            }
            return ResponseEntity.ok(
                    ResponseService.createSuccessResponse("Location deleted successfully", null)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to delete location: " + e.getMessage()));
        }
    }
}