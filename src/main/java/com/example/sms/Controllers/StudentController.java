package com.example.sms.Controllers;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.sms.Models.Student;
import com.example.sms.Repositories.CertificateRepository;
import com.example.sms.Services.ResponseService;
import com.example.sms.Services.StudentService;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Student Controller
 */
@RestController
@RequestMapping("/api/v1/students")
@CrossOrigin("*")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private CertificateRepository certificateRepository;

    @GetMapping("/today_sessions/{student_id}")
    public ResponseEntity<?> getTodaySessions(@PathVariable Integer student_id) {
        try {
            if (student_id == null || student_id <= 0) {
                return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse("Invalid student ID"));
            }

            List<Map<String, Object>> sessions = studentService.getTodaySessions(student_id);
            if (sessions.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(ResponseService.createSuccessResponse("No sessions found for today", null));
            }
            return ResponseEntity.ok(sessions);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to get today's sessions: " + e.getMessage()));
        }
    }

    @GetMapping("/count_by_grade")
    public ResponseEntity<?> countStudentsByGrade() {
        try {
            List<Map<String, Object>> counts = studentService.countStudentsByGrade();
            if (counts.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(ResponseService.createSuccessResponse("No student counts available", null));
            }
            return ResponseEntity.ok(counts);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to get student counts by grade: " + e.getMessage()));
        }
    }

    @GetMapping("/degree_rate/{student_id}")
    public ResponseEntity<?> getDegreeRate(@PathVariable Integer student_id) {
        try {
            if (student_id == null || student_id <= 0) {
                return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse("Invalid student ID"));
            }

            List<Map<String, Object>> degreeRate = studentService.getDegreeRate(student_id);
            if (degreeRate.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseService.createErrorResponse("No degree rate data found for student"));
            }
            return ResponseEntity.ok(degreeRate);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to get degree rate: " + e.getMessage()));
        }
    }

    @GetMapping("/subjects_number/{id}")
    public ResponseEntity<?> getSubjectsNumber(@PathVariable Integer id) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse("Invalid student ID"));
            }

            Integer count = studentService.SubjectsNumber(id);
            return ResponseEntity.ok(ResponseService.createSuccessResponse("Subjects count retrieved", count));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to get subjects count: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllStudents() {
        try {
            List<Student> students = studentService.getAllStudents();
            if (students.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(ResponseService.createSuccessResponse("No students found", null));
            }
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to retrieve students: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> addStudent(@RequestBody Student student) {
        try {
            if (student == null) {
                return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse("Student data is required"));
            }
            if (student.getUser().getUserId() == null 
                ) {
                return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse("User ID is required"));
            }

            Student createdStudent = studentService.addStudent(student);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseService.createSuccessResponse("Student created successfully", createdStudent));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to create student: " + e.getMessage()));
        }
    }

    @PutMapping("/edit/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Integer id, @RequestBody Student student) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse("Invalid student ID"));
            }
            if (student == null || student.getUser() == null) {
                return ResponseEntity.badRequest()
                    .body(ResponseService.createErrorResponse("Student data is required"));
            }

            student.getUser().setUserId(id); // Ensure the correct ID is set
            Student updatedStudent = studentService.updateStudent(student);
            return ResponseEntity.ok(ResponseService.createSuccessResponse("Student updated successfully", updatedStudent));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to update student: " + e.getMessage()));
        }
    }

    @GetMapping("/subject/{id}")
    public ResponseEntity<?> getStudentsBySubject(@PathVariable Integer id) {
        try {
            List<Student> students = studentService.getBySubjectId(id);
            if (students.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                        .body(ResponseService.createSuccessResponse("No students found", null));
            }
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Failed to retrieve students: " + e.getMessage()));
        }
    }

    @GetMapping("/without-parent")
    public List<Student> getStudentsWithoutParent() {
        return studentService.getStudentsWithoutParents();
    }

    @GetMapping("/without-certificate")
    public ResponseEntity<?> getStudentsWithoutCertificate() {
        try {
            List<Student> students = studentService.getAllStudents();
            if (students == null || students.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(ResponseService.createSuccessResponse("No students found", null));
            }
            List<Student> eligible = students.stream()
                .filter(s -> s != null && s.getStudentId() != null)
                .filter(s -> !certificateRepository.existsByStudentStudentId(s.getStudentId()))
                .collect(Collectors.toList());
            if (eligible.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(ResponseService.createSuccessResponse("No eligible students without certificates", null));
            }
            return ResponseEntity.ok(ResponseService.createSuccessResponse("Students without certificates retrieved successfully", eligible));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to retrieve students without certificates: " + e.getMessage()));
        }
    }
}