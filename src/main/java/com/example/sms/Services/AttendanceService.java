package com.example.sms.Services;

import java.sql.Date;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.example.sms.Models.Student;
import com.example.sms.Repositories.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.sms.Models.Attendance;
import com.example.sms.Models.Session;
import com.example.sms.Repositories.AttendanceRepository;
import com.example.sms.Repositories.SessionRepository;

@Service
public class AttendanceService{

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private SessionRepository sessionRepository;
    @Autowired
    private StudentRepository studentRepository;
    // Create a new attendance record
    public Attendance createAttendance(Attendance attendance) {
        // If session only has sessionId, fetch the complete session
        if (attendance.getSession() != null && attendance.getSession().getSessionId() != null) {
            Optional<Session> sessionOpt = sessionRepository.findById(attendance.getSession().getSessionId());
            if (sessionOpt.isPresent()) {
                attendance.setSession(sessionOpt.get());
            } else {
                throw new IllegalArgumentException("Session not found with ID: " + attendance.getSession().getSessionId());
            }
        }
        
        Date currentDate = Date.valueOf(LocalDate.now());
        attendance.setAttendDate(currentDate);
        return attendanceRepository.save(attendance);
    }

    // Retrieve a specific attendance record by its ID
    public Optional<Attendance> getAttendanceById(Integer id) {
        return attendanceRepository.findById(id);
    }

    // Retrieve all attendance records
    public List<Attendance> getAllAttendances() {
        return attendanceRepository.findAll();
    }

    // Update an existing attendance record
    public Attendance updateAttendance(Integer id, Attendance updatedAttendance) {
        System.out.println("AttendanceService: Updating attendance with ID: " + id);
        System.out.println("AttendanceService: Updated attendance data: " + updatedAttendance);
        
        return attendanceRepository.findById(id).map(attendance -> {
            System.out.println("AttendanceService: Found existing attendance: " + attendance);
            
            // If session only has sessionId, fetch the complete session
            if (updatedAttendance.getSession() != null && updatedAttendance.getSession().getSessionId() != null) {
                System.out.println("AttendanceService: Fetching session with ID: " + updatedAttendance.getSession().getSessionId());
                Optional<Session> sessionOpt = sessionRepository.findById(updatedAttendance.getSession().getSessionId());
                if (sessionOpt.isPresent()) {
                    attendance.setSession(sessionOpt.get());
                    System.out.println("AttendanceService: Session found and set");
                } else {
                    throw new IllegalArgumentException("Session not found with ID: " + updatedAttendance.getSession().getSessionId());
                }
            } else if (updatedAttendance.getSession() != null) {
                attendance.setSession(updatedAttendance.getSession());
            }
            
            // Only update attendDate if it's provided, otherwise keep the existing one
            if (updatedAttendance.getAttendDate() != null) {
                attendance.setAttendDate(updatedAttendance.getAttendDate());
            }
            
            // Update presents and absences
            if (updatedAttendance.getPresents() != null) {
                attendance.setPresents(updatedAttendance.getPresents());
            }
            if (updatedAttendance.getAbsences() != null) {
                attendance.setAbsences(updatedAttendance.getAbsences());
            }
            
            System.out.println("AttendanceService: Saving updated attendance: " + attendance);
            return attendanceRepository.save(attendance);
        }).orElseThrow(() -> new RuntimeException("Attendance not found with id: " + id));
    }

    public Map<String, List<Map<String, Object>>> getFormattedAttendanceStats() {

        List<Map<String, Object>> rawData = attendanceRepository.countOfAbsentAndAttendees();

        return rawData.stream()
                .collect(Collectors.groupingBy(
                        entry -> {
                            Object gradeName = entry.get("grade_name");
                            if (gradeName == null) {
                                throw new IllegalStateException("Missing grade_name in query result: " + entry);
                            }
                            return gradeName.toString(); // Group by grade
                        },
                        Collectors.mapping(entry -> {
                            Map<String, Object> studentData = new HashMap<>();
                            studentData.put("student_name", entry.get("student_name"));
                            studentData.put("Continues", entry.get("Continues"));
                            studentData.put("Splitted", entry.get("Splitted"));
                            return studentData;
                        }, Collectors.toList())
                ));
    }


    public List<Map<String, Object>> getAttendancePercentageByStudentId(Integer studentId){
    return attendanceRepository.getAttendancePercentageByStudentId(studentId);
}

public Map<String, Object> getAttendanceStatsByStudentId(Integer studentId){

    return attendanceRepository.getAttendanceStatsByStudentId(studentId);
}
public List<Map<String, Object>> AbsenceDays(){
        return attendanceRepository.AbsenceDays();
}
public List<Map<String, Object>> getAttendnaceGrades(
        Date startDate,
        Date endDate
){
        return attendanceRepository.getAttendanceGrades(startDate, endDate);
}
public List<Attendance> findByTeacherId(Integer teacherId){
        return attendanceRepository.findByTeacherId(teacherId);
}
public List<Attendance> getAttendanceIdByClass(Integer id){
        return attendanceRepository.getAttendanceIdByClass(id);}
    public List<Attendance> getAttendanceIdBySubjectId(Integer id){
        return attendanceRepository.getAttendanceIdBySubjectId(id);
    }
    public List<Attendance> findByTeacherEntityId(Integer teacherId) {
        return attendanceRepository.findByTeacherEntityId(teacherId);
}
    public List<Map<String, Object>> getAttendanceRecords(Integer studentId){return attendanceRepository.getAttendanceRecords(studentId);}

    public List<Student> getStudentsByAttendanceId(Integer attendanceId) {
        System.out.println("AttendanceService: Fetching students by attendance ID: " + attendanceId);
        if (attendanceId == null || attendanceId <= 0) {
            throw new IllegalArgumentException("Invalid attendance ID");
        }

        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new RuntimeException("Attendance not found with id: " + attendanceId));

        if (attendance.getSession() == null) {
            throw new RuntimeException("Attendance has no session associated");
        }

        Session session = attendance.getSession();
        if (session.getClassEntity() == null || session.getClassEntity().getClassId() == null) {
            throw new RuntimeException("Session has no class associated");
        }

        Integer classId = session.getClassEntity().getClassId();
        System.out.println("AttendanceService: Resolved classId " + classId + " from session " + session.getSessionId());
        return studentRepository.findByStudentClassClassId(classId);
    }
}
