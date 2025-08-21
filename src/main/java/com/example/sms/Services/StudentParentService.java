package com.example.sms.Services;


import org.springframework.stereotype.Service;

import com.example.sms.Models.StudentParent;
import com.example.sms.Repositories.ParentRepository;
import com.example.sms.Repositories.StudentParentRepository;
import com.example.sms.Repositories.StudentRepository;

import java.util.List;

@Service
public class StudentParentService {
    private final StudentParentRepository studentParentRepository;
    private final StudentRepository studentRepository;
    private final ParentService parentService;
    private final ParentRepository parentRepository;

    
    public StudentParentService(ParentRepository parentRepository,
                                 StudentRepository studentRepository,
                                 StudentParentRepository studentParentRepository,
                                 ParentService parentService) {
        this.studentRepository = studentRepository;
        this.studentParentRepository = studentParentRepository;
        this.parentService = parentService;
        this.parentRepository = parentRepository;
    }

    // ✅ Add and link parent to student
    public StudentParent addLink(StudentParent request) {
        
        

        return studentParentRepository.save(request);
    }

    // ✅ Get all student-parent links
    public List<StudentParent> getAllLinks() {
        return studentParentRepository.findAll();
    }

    // ✅ Get a specific student-parent link by ID
    public StudentParent getLinkById(int id) {
        return studentParentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Link not found"));
    }

    // Edit an existing link (update parent data or change student)
    public StudentParent updateLink(int linkId, StudentParent updatedData) {
        
        updatedData.setId(linkId);
        return studentParentRepository.save(updatedData);
    }
}
