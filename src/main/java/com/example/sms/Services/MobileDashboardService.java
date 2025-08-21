package com.example.sms.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class MobileDashboardService {

    @Autowired
    private StudentAttendanceService studentAttendanceService;
    @Autowired
    private UserService userService;
    @Autowired
    private ExamService examService;
    @Autowired
    private SessionService sessionService;
    @Autowired
    private DegreeService degreeService;
    @Autowired
    private AssignmentService assignmentService;
    @Autowired
    private StudentService studentService;
    @Autowired
    private TeacherService teacherService;
    @Autowired
    private AttendanceService attendanceService;
    public Map<String, Object> getDashboardOverview() throws Exception {
        Map<String, Object> response = new HashMap<>();
        // Basic stats group
        response.put("usersCount", userService.getCountOfUsers());
        response.put("dailyAttendance", studentAttendanceService.getAttendanceDailyPercentage());
        response.put("dailyAttendanceAnalytics", studentAttendanceService.getTodayAttendanceCounts());
        response.put("upcomingExamsCount", examService.getUpcomingExams());

        return response;
    }

    public Map<String, Object> getDashboardAcademics(Integer userId) throws Exception {
        Map<String, Object> response = new HashMap<>();
        Integer studentId = studentService.findStudentIdByUserId(userId);

        if (studentId == null) {
            throw new Exception("Student not found for user ID: " + userId);
        }

        // Academics group
        response.put("upcomingSessions", sessionService.getTodaySessionsByStudentId(studentId));
        response.put("pendingAssignments", assignmentService.getPendingAssignments(studentId));
        response.put("attendanceRate", studentAttendanceService.AttendanceStates(studentId));
        response.put("recentDegrees", degreeService.getRecentDegreesMobile(studentId));
        return response;
    }

    public Map<String, Object> getTodayClasses(Integer userId) throws Exception {
        Map<String, Object> response = new HashMap<>();
        Integer studentId = studentService.findStudentIdByUserId(userId);

        if (studentId == null) {
            throw new Exception("Student not found for user ID: " + userId);
        }

        // Today's classes only
        response.put("todayClasses", sessionService.getTodaySessionsByStudentId(studentId));

        return response;
    }
    public Map<String, Object> getTodaySessionByTeacherId(Integer userId) {
        Map<String, Object> response = new HashMap<>();

        // Today's classes only
        response.put("teacherTodayClasses", sessionService.getTodaySessionByTeacherId(userId));
        response.put("classPerformance", teacherService.classPerformance(userId));
        response.put("studentsCount", teacherService.studentsCount(userId));
        response.put("subjectsCount", teacherService.subjectsCount(userId));
        response.put("assignmentsCount", teacherService.assignmentsCount(userId));
        response.put("classNotes", teacherService.classNotes(userId));
        response.put("pendingAssignments", teacherService.getPendingAssignments(userId));
        response.put("teacher", teacherService.getTeacherFirstName(userId));
        return response;
    }
    public Map<String, Object> getAttendanceData(Integer id){
        Map<String, Object> response = new HashMap<>();
        Integer studentId = studentService.findStudentIdByUserId(id);
        response.put("weekAttendance", studentAttendanceService.getWeekAttendedDays(studentId));
        response.put("attendanceRecords", attendanceService.getAttendanceRecords(studentId));
        return response;
    }
}