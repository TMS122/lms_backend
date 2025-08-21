package com.example.sms.Controllers;

import com.example.sms.Models.Teacher;
import com.example.sms.Services.ResponseService;
import com.example.sms.Services.TeacherService;
import com.example.sms.Services.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/teachers")
public class TeacherController {
    @Autowired
    private TeacherService teacherService;
    @Autowired
    private SessionService sessionService;

    @GetMapping
    public Map<String, Object> getAllTeachers() {
        try {
            List<Teacher> teachers = teacherService.getAllTeachers();
            return ResponseService.createSuccessResponse("Teachers retrieved successfully", teachers);
        } catch (Exception e) {
            return ResponseService.createErrorResponse(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Map<String, Object> getTeacherById(@PathVariable Integer id) {
        try {
            Optional<Teacher> teacher = teacherService.getTeacherById(id);
            return teacher.map(value -> ResponseService.createSuccessResponse("Teacher retrieved successfully", value))
                    .orElseGet(() -> ResponseService.createErrorResponse("Teacher not found"));
        } catch (Exception e) {
            return ResponseService.createErrorResponse(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public Map<String, Object> getTeacherByUserId(@PathVariable Integer userId) {
        try {
            Optional<Teacher> teacher = teacherService.getTeacherByUserId(userId);
            return teacher.map(value -> ResponseService.createSuccessResponse("Teacher retrieved successfully", value))
                    .orElseGet(() -> ResponseService.createErrorResponse("Teacher not found for this user"));
        } catch (Exception e) {
            return ResponseService.createErrorResponse(e.getMessage());
        }
    }

    @PostMapping
    public Map<String, Object> createTeacher(@RequestBody Teacher teacher) {
        try {
            Teacher newTeacher = teacherService.createTeacher(teacher);
            return ResponseService.createSuccessResponse("Teacher created successfully", newTeacher);
        } catch (Exception e) {
            return ResponseService.createErrorResponse(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Map<String, Object> updateTeacher(@PathVariable Integer id, @RequestBody Teacher teacher) {
        try {
            Teacher updatedTeacher = teacherService.updateTeacher(id, teacher);
            return ResponseService.createSuccessResponse("Teacher updated successfully", updatedTeacher);
        } catch (Exception e) {
            return ResponseService.createErrorResponse(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteTeacher(@PathVariable Integer id) {
        try {
            teacherService.deleteTeacher(id);
            return ResponseService.createSuccessResponse("Teacher deleted successfully", null);
        } catch (Exception e) {
            return ResponseService.createErrorResponse(e.getMessage());
        }
    }

    @GetMapping("/students/{userId}")
    public ResponseEntity<Map<String, Object>> getStudents(@PathVariable Integer userId) {
        try {
            List<Map<String, Object>> students = teacherService.getStudents(userId);

            if (students == null || students.isEmpty()) {
                return ResponseEntity.ok(ResponseService.createErrorResponse("No students found for this teacher"));
            }

            return ResponseEntity.ok(ResponseService.createSuccessResponse("Students retrieved successfully", students));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/classes/{userId}")
    public ResponseEntity<Map<String, Object>> getClasses(@PathVariable Integer userId) {
        try {
            List<Map<String, Object>> classes = teacherService.getClasses(userId);

            if (classes == null || classes.isEmpty()) {
                return ResponseEntity.ok(ResponseService.createErrorResponse("No classes found for this teacher"));
            }

            return ResponseEntity.ok(ResponseService.createSuccessResponse("Classes retrieved successfully", classes));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/subjects/{userId}")
    public ResponseEntity<Map<String, Object>> getSubjects(@PathVariable Integer userId) {
        try {
            List<Map<String, Object>> subjects = teacherService.getSubjects(userId);

            if (subjects == null || subjects.isEmpty()) {
                return ResponseEntity.ok(ResponseService.createErrorResponse("No subjects found for this teacher"));
            }

            return ResponseEntity.ok(ResponseService.createSuccessResponse("Subjects retrieved successfully", subjects));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse(e.getMessage()));
        }
    }

    
    

    @GetMapping("/sessions-without-attendance/{userId}")
    public ResponseEntity<Map<String, Object>> getSessionsWithoutAttendance(@PathVariable Integer userId) {
        try {
            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("Invalid user ID"));
            }

            List<com.example.sms.Models.Session> sessions = sessionService.getSessionsWithoutAttendanceByTeacherUserId(userId);

            if (sessions == null || sessions.isEmpty()) {
                return ResponseEntity.ok(ResponseService.createErrorResponse("No sessions without attendance found for this teacher"));
            }

            return ResponseEntity.ok(ResponseService.createSuccessResponse("Sessions without attendance retrieved successfully", sessions));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse(e.getMessage()));
        }
    }
}