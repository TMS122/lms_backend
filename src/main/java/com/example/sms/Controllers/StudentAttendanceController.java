package com.example.sms.Controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.sms.DTO.StudentAttendanceRequest;
import com.example.sms.Models.Attendance;
import com.example.sms.Models.Student;
import com.example.sms.Models.StudentAttendance;
import com.example.sms.Repositories.AttendanceRepository;
import com.example.sms.Repositories.StudentRepository;
import com.example.sms.Services.ResponseService;
import com.example.sms.Services.StudentAttendanceService;

import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping({"/api/v1/students_attendances", "/api/v1/student_attendances"})
public class StudentAttendanceController {

    @Autowired
    private StudentAttendanceService service;

    @Autowired
    private AttendanceRepository attendanceRepo;

    @Autowired
    private StudentRepository userRepo;

    @GetMapping
    public ResponseEntity<?> getAllStudentsAttendances() {
        try {
            List<StudentAttendance> attendances = service.getStudentAttendance();
            if (attendances.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(ResponseService.createSuccessResponse("No attendance records found", null));
            }
            return ResponseEntity.ok(attendances);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to retrieve attendance records: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentAttendanceById(@PathVariable Integer id) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse("Invalid student attendance ID"));
            }

            StudentAttendance attendance = service.getStudentAttendanceById(id);
            if (attendance == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseService.createErrorResponse("Student attendance not found with ID: " + id));
            }
            return ResponseEntity.ok(attendance);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to retrieve student attendance: " + e.getMessage()));
        }
    }

    @PostMapping("/bulk")
    public ResponseEntity<?> addStudentAttendancesBulk(@RequestBody List<StudentAttendanceRequest> requests) {
        try {
            if (requests == null || requests.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("Attendance data is required"));
            }

            List<StudentAttendance> attendances = new ArrayList<>();
            List<String> validationErrors = new ArrayList<>();

            for (StudentAttendanceRequest request : requests) {
                try {
                    Attendance attendance = attendanceRepo.findById(request.getAttendanceId())
                            .orElseThrow(() -> new IllegalArgumentException("Attendance not found with ID: " + request.getAttendanceId()));

                    Student student = userRepo.findById(request.getStudentId())
                            .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + request.getStudentId()));

                    StudentAttendance sa = new StudentAttendance();
                    sa.setAttendance(attendance);
                    sa.setStudent(student);
                    sa.setStatus(request.getStatus());
                    sa.setNotes(request.getNotes());

                    attendances.add(sa);
                } catch (Exception e) {
                    validationErrors.add("Invalid data in record: " + e.getMessage());
                }
            }

            if (!validationErrors.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("Validation errors: " + String.join(", ", validationErrors)));
            }

            List<StudentAttendance> savedAttendances = service.addStudentAttendances(attendances);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ResponseService.createSuccessResponse("Attendance records saved successfully", savedAttendances));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to save attendance records: " + e.getMessage()));
        }
    }

   @PostMapping
public ResponseEntity<?> addStudentAttendances(@RequestBody @Valid StudentAttendanceRequest req) {
    try {
        Attendance attendance = attendanceRepo.findById(req.getAttendanceId())
            .orElseThrow(() -> new IllegalArgumentException("Attendance not found with ID: " + req.getAttendanceId()));
        Student student = userRepo.findById(req.getStudentId())
            .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + req.getStudentId()));

        StudentAttendance sa = new StudentAttendance();
        sa.setAttendance(attendance);
        sa.setStudent(student);
        sa.setStatus(req.getStatus());
        sa.setNotes(req.getNotes());

        StudentAttendance savedAttendance = service.addStudentAttendance(sa);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ResponseService.createSuccessResponse("Student attendance record created successfully", savedAttendance));
    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest()
            .body(ResponseService.createErrorResponse(e.getMessage()));
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ResponseService.createErrorResponse("Failed to save attendance record: " + e.getMessage()));
    }
}

    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudentAttendance(@PathVariable Integer id, @RequestBody Map<String, Object> studentJson) {
        try {
            System.out.println("Updating student attendance with ID: " + id);
            System.out.println("Request payload: " + studentJson);
            
            if (studentJson == null) {
                return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse("Attendance data is required"));
            }

            if (studentJson.get("attendance") == null || studentJson.get("student") == null) {
                return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse("Missing attendance or student data"));
            }

            // Safe type casting to handle different numeric types from JSON
            Map<String, Object> attendanceMap = (Map<String, Object>) studentJson.get("attendance");
            Map<String, Object> studentMap = (Map<String, Object>) studentJson.get("student");
            
            Integer attendanceId = convertToInteger(attendanceMap.get("attendanceId"));
            Integer studentId = convertToInteger(studentMap.get("studentId"));
            String status = (String) studentJson.get("status");
            String notes = (String) studentJson.get("notes");

            System.out.println("Parsed values - AttendanceId: " + attendanceId + ", StudentId: " + studentId + ", Status: " + status);

            if (attendanceId == null || studentId == null || status == null) {
                return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse("Missing required fields: attendanceId, studentId, or status"));
            }

            Attendance attendance = attendanceRepo.findById(attendanceId)
                .orElseThrow(() -> new IllegalArgumentException("Attendance not found with ID: " + attendanceId));
            Student student = userRepo.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));

            System.out.println("Found attendance: " + attendance.getAttendanceId() + ", Found student: " + student.getStudentId());

            StudentAttendance sa = new StudentAttendance();
            sa.setAttendance(attendance);
            sa.setStudent(student);
            sa.setStatus(status);
            sa.setNotes(notes);

            StudentAttendance updatedAttendance = service.updateStudentAttendance(id, sa);
            System.out.println("Successfully updated student attendance: " + updatedAttendance.getStudentAttendanceId());
            
            return ResponseEntity.ok()
                .body(ResponseService.createSuccessResponse("Student attendance record updated successfully", updatedAttendance));
        } catch (IllegalArgumentException e) {
            System.err.println("Validation error in updateStudentAttendance: " + e.getMessage());
            return ResponseEntity.badRequest()
                .body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            System.err.println("Error in updateStudentAttendance: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to update attendance record: " + e.getMessage()));
        }
    }

    private Integer convertToInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof Long) {
            return ((Long) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudentAttendance(@PathVariable Integer id) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse("Invalid student attendance ID"));
            }

            service.deleteStudentAttendance(id);
            return ResponseEntity.ok()
                .body(ResponseService.createSuccessResponse("Student attendance record deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to delete attendance record: " + e.getMessage()));
        }
    }

    @GetMapping("/attendance_summary/{student_id}")
    public ResponseEntity<?> attendanceSummary(@PathVariable Integer student_id) {
        try {
            if (student_id == null || student_id <= 0) {
                return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse("Invalid student ID"));
            }

            Map<String, Object>  summary = service.attendanceSummary(student_id);
            if (summary == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseService.createErrorResponse("No attendance summary found for student ID: " + student_id));
            }
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to get attendance summary: " + e.getMessage()));
        }
    }
     @GetMapping("/attendance_summary")
    public ResponseEntity<?> globalAttendanceSummary() {
        try {
            List<Map<String, Object>>  summary = service.globalAttendanceSummary();
            if (summary == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseService.createErrorResponse("No attendance summary found"));
            }
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to get attendance summary: " + e.getMessage()));
        }
    }
}