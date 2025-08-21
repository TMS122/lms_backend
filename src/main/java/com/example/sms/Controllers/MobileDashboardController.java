package com.example.sms.Controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.sms.Services.MobileDashboardService;
import com.example.sms.Services.ResponseService;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/v1/mobile-dashboard")
public class MobileDashboardController {

    @Autowired
    private MobileDashboardService mobileDashboardService;

    @GetMapping("/overview")
    public ResponseEntity<?> getDashboardOverview() {
        try {

            Map<String, Object> overviewData = mobileDashboardService.getDashboardOverview();

            if (overviewData.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body(ResponseService.createSuccessResponse("No overview data available", null));
            }

            return ResponseEntity.ok(
                    ResponseService.createSuccessResponse("Dashboard overview retrieved successfully", overviewData)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to retrieve dashboard overview: " + e.getMessage()));
        }
    }

    @GetMapping("/student/{userId}")
    public ResponseEntity<?> getDashboardAcademics(@PathVariable Integer userId) {
        try {
            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("Invalid user ID"));
            }

            Map<String, Object> academicsData = mobileDashboardService.getDashboardAcademics(userId);

            if (academicsData.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body(ResponseService.createSuccessResponse("No academics data available", null));
            }

            return ResponseEntity.ok(
                    ResponseService.createSuccessResponse("Dashboard academics retrieved successfully", academicsData)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to retrieve academics data: " + e.getMessage()));
        }
    }

    @GetMapping("/today-classes/{userId}")
    public ResponseEntity<?> getTodayClasses(@PathVariable Integer userId) {
        try {
            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("Invalid user ID"));
            }

            Map<String, Object> todayClasses = mobileDashboardService.getTodayClasses(userId);

            if (todayClasses.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body(ResponseService.createSuccessResponse("No classes today", null));
            }

            return ResponseEntity.ok(
                    ResponseService.createSuccessResponse("Today's classes retrieved successfully", todayClasses)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to retrieve today's classes: " + e.getMessage()));
        }
    }
    @GetMapping("/teacher/{userId}")
    public ResponseEntity<?> getTodaySessionByTeacherId(@PathVariable Integer userId) {
        try {
            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("Invalid user ID"));
            }

            Map<String, Object> todayClasses = mobileDashboardService.getTodaySessionByTeacherId(userId);

            if (todayClasses.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body(ResponseService.createSuccessResponse("No teacher's data", null));
            }

            return ResponseEntity.ok(
                    ResponseService.createSuccessResponse("Teacher dashboard retrieved successfully", todayClasses)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to retrieve today's classes: " + e.getMessage()));
        }
    }
    @GetMapping("/attendance/{userId}")
    public ResponseEntity<?> getAttendanceData(@PathVariable Integer userId) {
        try {
            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("Invalid user ID"));
            }

            Map<String, Object> todayClasses = mobileDashboardService.getAttendanceData(userId);

            if (todayClasses.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body(ResponseService.createSuccessResponse("No teacher's data", null));
            }

            return ResponseEntity.ok(
                    ResponseService.createSuccessResponse("Teacher dashboard retrieved successfully", todayClasses)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to retrieve data: " + e.getMessage()));
        }
    }

}