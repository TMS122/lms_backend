package com.example.sms.Services;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.sms.Models.StudentAttendance;
import com.example.sms.Repositories.StudentAttendanceRepository;
import java.util.List;
@Service
public class StudentAttendanceService {
    @Autowired
    private  StudentAttendanceRepository studentAttendanceRepository;

    public List<StudentAttendance> getStudentAttendance(){
        return studentAttendanceRepository.findAll();
    }
    
    public StudentAttendance getStudentAttendanceById(Integer id){
        return studentAttendanceRepository.findById(id)
            .orElse(null);
    }
    public List<StudentAttendance> addStudentAttendances(List<StudentAttendance> student){
        return studentAttendanceRepository.saveAll(student);
    }
    
    public StudentAttendance addStudentAttendance(StudentAttendance studentAttendance){
        return studentAttendanceRepository.save(studentAttendance);
    }
    
    public StudentAttendance updateStudentAttendance(Integer id, StudentAttendance studentAttendance){
        return studentAttendanceRepository.findById(id)
            .map(existing -> {
                existing.setAttendance(studentAttendance.getAttendance());
                existing.setStudent(studentAttendance.getStudent());
                existing.setStatus(studentAttendance.getStatus());
                existing.setNotes(studentAttendance.getNotes());
                return studentAttendanceRepository.save(existing);
            })
            .orElseThrow(() -> new RuntimeException("Student attendance not found with id: " + id));
    }
    
    public void deleteStudentAttendance(Integer id){
        if (!studentAttendanceRepository.existsById(id)) {
            throw new RuntimeException("Student attendance not found with id: " + id);
        }
        studentAttendanceRepository.deleteById(id);
    }
    public Map<String, Object>  attendanceSummary(Integer student_id){
        return studentAttendanceRepository.attendanceSummary(student_id);
    }
    public List<Map<String, Object>> globalAttendanceSummary(){
        return studentAttendanceRepository.globalAttendanceSummary();
    }
    public Integer AttendanceStates(Integer id){
        return studentAttendanceRepository.AttendanceStates(id);
    }
    public Integer getAttendanceDailyPercentage(){
        return studentAttendanceRepository.getAttendanceDailyPercentage();
    }
    public List<Map<String, Object>> getWeekAttendedDays(Integer studentId){
        return studentAttendanceRepository.getWeekAttendedDays(studentId);
    }
    public Map<String, Object> getTodayAttendanceCounts(){
        return studentAttendanceRepository.getTodayAttendanceCounts();
    }
}
