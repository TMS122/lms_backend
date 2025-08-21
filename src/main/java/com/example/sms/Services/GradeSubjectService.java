package com.example.sms.Services;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.sms.Models.GradeSubject;
import com.example.sms.Models.Grade;
import com.example.sms.Models.Subject;
import com.example.sms.Models.Teacher;
import com.example.sms.Repositories.GradeSubjectRepository;
import com.example.sms.Repositories.GradeRepository;
import com.example.sms.Repositories.SubjectRepository;
import com.example.sms.Repositories.TeacherRepository;

@Service
public class GradeSubjectService {

    @Autowired
    private GradeSubjectRepository gradeSubjectRepository;

    @Autowired
    private GradeRepository gradeRepository;
    @Autowired
    private SubjectRepository subjectRepository;
    @Autowired
    private TeacherRepository teacherRepository;

    // Create a new grade-subject record
    public GradeSubject createGradeSubject(GradeSubject gradeSubject) {
        // Attach managed entities to avoid transient errors
        if (gradeSubject.getGrade() != null && gradeSubject.getGrade().getGradeId() != null) {
            Grade managedGrade = gradeRepository.findById(gradeSubject.getGrade().getGradeId())
                    .orElseThrow(() -> new IllegalArgumentException("Grade not found"));
            gradeSubject.setGrade(managedGrade);
        }
        if (gradeSubject.getSubject() != null && gradeSubject.getSubject().getSubjectId() != null) {
            Subject managedSubject = subjectRepository.findById(gradeSubject.getSubject().getSubjectId())
                    .orElseThrow(() -> new IllegalArgumentException("Subject not found"));
            gradeSubject.setSubject(managedSubject);
        }
        if (gradeSubject.getTeacher() != null) {
            // Prefer teacherId if provided
            Teacher managedTeacher = null;
            if (gradeSubject.getTeacher().getTeacherId() != null) {
                managedTeacher = teacherRepository.findById(gradeSubject.getTeacher().getTeacherId())
                        .orElse(null);
            }
            if (managedTeacher == null) {
                throw new IllegalArgumentException("Teacher not found");
            }
            gradeSubject.setTeacher(managedTeacher);
        
        
        }
        return gradeSubjectRepository.save(gradeSubject);
    }

    // Retrieve a grade-subject record by ID
    public Optional<GradeSubject> getGradeSubjectById(Integer id) {
        return gradeSubjectRepository.findById(id);
    }

    // Retrieve all grade-subject records
    public List<GradeSubject> getAllGradeSubjects() {
        return gradeSubjectRepository.findAll();
    }

    // Update an existing grade-subject record
    public GradeSubject updateGradeSubject(Integer id, GradeSubject updated) {
        return gradeSubjectRepository.findById(id).map(gs -> {
            // attach managed references if provided
            if (updated.getGrade() != null && updated.getGrade().getGradeId() != null) {
                Grade managedGrade = gradeRepository.findById(updated.getGrade().getGradeId())
                        .orElseThrow(() -> new IllegalArgumentException("Grade not found"));
                gs.setGrade(managedGrade);
            }
            if (updated.getSubject() != null && updated.getSubject().getSubjectId() != null) {
                Subject managedSubject = subjectRepository.findById(updated.getSubject().getSubjectId())
                        .orElseThrow(() -> new IllegalArgumentException("Subject not found"));
                gs.setSubject(managedSubject);
            }
            if (updated.getTeacher() != null) {
                Teacher managedTeacher = null;
                if (updated.getTeacher().getTeacherId() != null) {
                    managedTeacher = teacherRepository.findById(updated.getTeacher().getTeacherId())
                            .orElse(null);
                }
                if (managedTeacher == null) {
                    throw new IllegalArgumentException("Teacher not found");
                }
                gs.setTeacher(managedTeacher);
            
            
    }return gradeSubjectRepository.save(gs);}).orElseThrow(() -> new RuntimeException("GradeSubject not found with id: " + id));
    }

    public List<Map<String, Long>> getCountOfTeachers(){
        return gradeSubjectRepository.getCountOfTeachersForEachSubject();
    }
}
