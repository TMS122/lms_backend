package com.example.sms.Services;

import com.example.sms.Models.Teacher;
import com.example.sms.Repositories.TeacherRepository;
import com.example.sms.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TeacherService {
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private UserRepository userRepository;

    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    public Optional<Teacher> getTeacherById(Integer id) {
        return teacherRepository.findById(id);
    }

    public Optional<Teacher> getTeacherByUserId(Integer userId) {
        return teacherRepository.findByUser_UserId(userId);
    }

    public Teacher createTeacher(Teacher teacher) {
        if (teacherRepository.existsByUser_UserId(teacher.getUser().getUserId())) {
            throw new RuntimeException("User is already assigned as a teacher");
        }
        return teacherRepository.save(teacher);
    }

    public Teacher updateTeacher(Integer id, Teacher teacherDetails) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found with id: " + id));

        // Update basic fields
        teacher.setSpecialization(teacherDetails.getSpecialization());
        teacher.setYearsOfExperience(teacherDetails.getYearsOfExperience());
        teacher.setQualification(teacherDetails.getQualification());


        return teacherRepository.save(teacher);
    }

    public void deleteTeacher(Integer id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found with id: " + id));
        teacherRepository.delete(teacher);
    }
    public Integer findTeacherIdByUserId(Integer userId){
        return userRepository.findTeacherIdByUserId(userId);
    }
    public List<Map<String, Object>> classPerformance(Integer userId){
        return teacherRepository.classPerformance(findTeacherIdByUserId(userId));
    }
    public Optional<Integer> studentsCount(Integer userId){
        return teacherRepository.studentsCount(findTeacherIdByUserId(userId));
    }
    public Optional<Integer> subjectsCount(Integer userId){
        return teacherRepository.subjectsCount(findTeacherIdByUserId(userId));
    }
    public Optional<Integer> assignmentsCount(Integer userId){
        return teacherRepository.assignmentsCount(findTeacherIdByUserId(userId));
    }
    public List<Map<String, Object>> classNotes(Integer userId){
        return teacherRepository.classNotes(findTeacherIdByUserId(userId));
    }
    public List<Map<String, Object>> getStudents(Integer teacherId){
        return teacherRepository.getStudents(teacherId);
    }
    public List<Map<String, Object>> getClasses(Integer teacherId){
        return teacherRepository.getClasses(teacherId);
    }
    public List<Map<String,Object>> getSubjects(Integer teacherId){
        return teacherRepository.getSubjects(teacherId);
    }
    public List<Map<String,Object>> getPendingAssignments(Integer teacherId){return teacherRepository.getPendingAssignments(teacherId);}
    public List<Map<String, Object>>  getTeacherFirstName(Integer teacherId){return teacherRepository.getTeacherFirstName(teacherId);}
}