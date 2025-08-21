package com.example.sms.Controllers;

import com.example.sms.DTO.LinkParentRequest;
import com.example.sms.Models.Parent;
import com.example.sms.Models.Student;
import com.example.sms.Models.StudentParent;
import com.example.sms.Repositories.ParentRepository;
import com.example.sms.Repositories.StudentRepository;
import com.example.sms.Services.ResponseService;
import com.example.sms.Services.StudentParentService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/students_parent")
@CrossOrigin(origins = "*")
public class StudentParentController {
    @Autowired
    private StudentParentService studentParentService;
    @Autowired
    private ParentRepository parentRepository;
    @Autowired
    private StudentRepository studentRepository;
    @PostMapping
    public ResponseEntity<?> addParentAndLink(@RequestBody LinkParentRequest request) {
        try {
            if (request == null || request.getStudentId() == null || request.getParentId() == null) {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("StudentId and ParentId are required"));
            }

            StudentParent studentParent = new StudentParent();
            // You'll need to fetch the actual Parent and Student entities here
            Parent parent = parentRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent not found"));
            Student student = studentRepository.findById(request.getStudentId())
                    .orElseThrow(() -> new RuntimeException("Student not found"));

            studentParent.setParent(parent);
            studentParent.setStudent(student);
            studentParent.setRelationship(request.getRelationShip());

            StudentParent saved = studentParentService.addLink(studentParent);

            if (saved == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(ResponseService.createErrorResponse("Failed to save parent-student relationship"));
            }

            return ResponseEntity.ok(
                    ResponseService.createSuccessResponse("Parent linked to student successfully", saved)
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseService.createErrorResponse("Error: " + e.getMessage()));
        }
    }
    @GetMapping
    public ResponseEntity<?> getAllLinks() {
        try {
            List<StudentParent> links = studentParentService.getAllLinks();
            return ResponseEntity.ok(ResponseService.createSuccessResponse("Fetched successfully", links));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Error: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editStudentParentLink(
        @PathVariable int id,
        @RequestBody StudentParent request) {
        try {
            StudentParent updated = studentParentService.updateLink(id, request);
            return ResponseEntity.ok(ResponseService.createSuccessResponse("Updated successfully", updated));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseService.createErrorResponse("Failed to update: " + e.getMessage()));
        }
    }
}
