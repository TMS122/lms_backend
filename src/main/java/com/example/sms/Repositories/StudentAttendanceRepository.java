package com.example.sms.Repositories;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.sms.Models.StudentAttendance;


public interface StudentAttendanceRepository extends JpaRepository<StudentAttendance, Integer> {
    @Query(value="""
    SELECT 
    u.user_id AS userId,
    100.0 * COUNT(CASE WHEN sa.status = 'Present' THEN 1 END) / COUNT(*) AS presentPercentage,
    100.0 * COUNT(CASE WHEN sa.status = 'Absent' THEN 1 END) / COUNT(*) AS absentPercentage,
    100.0 * COUNT(CASE WHEN sa.status = 'Late' THEN 1 END) / COUNT(*) AS latePercentage
FROM 
    student_attendances sa
JOIN 
    students st ON sa.student_id = st.student_id
JOIN 
    users u ON st.user_id = u.user_id
WHERE 
    u.user_id = :id
GROUP BY 
    u.user_id
    """, nativeQuery=true)
Map<String, Object> attendanceSummary(@Param("id") Integer id);

@Query(value="""
    SELECT 
    g.grade_name,
    s.type AS session_type,
    COUNT(CASE WHEN sa.status = 'Present' THEN 1 END) AS present_count,
    COUNT(CASE WHEN sa.status = 'Absent' THEN 1 END) AS absent_count,
    COUNT(CASE WHEN sa.status = 'Late' THEN 1 END) AS late_count,
    COUNT(*) AS total_sessions,
    ROUND(COUNT(CASE WHEN sa.status = 'Present' THEN 1 END) * 100.0 / COUNT(*), 2) AS attendance_percentage
FROM 
    student_attendances sa
JOIN 
    attendances a ON sa.attendance_id = a.attendance_id
JOIN 
    sessions s ON a.session_id = s.session_id
JOIN 
    grades_subjects gs ON s.grade_subject_id = gs.grade_subject_id
JOIN 
    grades g ON gs.grade_id = g.grade_id
JOIN 
    students st ON sa.student_id = st.student_id
WHERE 
    a.attend_date BETWEEN CURRENT_DATE - INTERVAL '7 days' AND CURRENT_DATE
GROUP BY 
    g.grade_name, s.type
ORDER BY 
    g.grade_name, s.type;
    """, nativeQuery=true)
List<Map<String, Object>> globalAttendanceSummary();
    @Query(
            value = """
                     SELECT
                        ROUND(
                            (SUM(CASE WHEN sa.status IN ('Present', 'Late') THEN 1 ELSE 0 END)) * 100.0 /
                            NULLIF(COUNT(sa.student_attendance_id), 0),
                        2) AS weekly_attendance_percentage
                    FROM
                        student_attendances sa
                    JOIN
                        attendances a ON sa.attendance_id = a.attendance_id
                    WHERE
                        sa.student_id = :student_id
                        AND a.attend_date BETWEEN CURRENT_DATE - INTERVAL '7 days' AND CURRENT_DATE
                    """, nativeQuery = true
    )
    Integer AttendanceStates(@Param("student_id") Integer studentId);
    @Query(
            value = """
                        SELECT
                        ROUND(
                            (SUM(CASE WHEN sa.status IN ('Present', 'Late') THEN 1 ELSE 0 END)) * 100.0 /
                            NULLIF(COUNT(sa.student_attendance_id), 0),
                        2) AS weekly_attendance_percentage
                    FROM
                        student_attendances sa
                    JOIN
                        attendances a ON sa.attendance_id = a.attendance_id
                    WHERE
                         a.attend_date BETWEEN CURRENT_DATE - INTERVAL '7 days' AND CURRENT_DATE
                    """, nativeQuery = true
    )
    Integer getAttendanceDailyPercentage();
    @Query(
            value = """
                    WITH week_days AS (
                                       SELECT
                                           CAST(date_trunc('week', CURRENT_DATE) AS date) + i AS day
                                       FROM generate_series(0, 6) AS i
                                   )
                                   SELECT
                                       TO_CHAR(md.day, 'Day') AS day_name,
                                       CASE
                                           WHEN sa.status = 'Present' THEN true
                                           WHEN sa.status = 'Late' THEN true
                                           ELSE false
                                       END AS attended
                                   FROM week_days md
                                   LEFT JOIN attendances a
                                       ON a.attend_date = md.day
                                   LEFT JOIN student_attendances sa
                                       ON sa.attendance_id = a.attendance_id
                                       AND sa.student_id = :student_id
                                   ORDER BY md.day;
                    
                    """, nativeQuery = true
    )
    List<Map<String, Object>> getWeekAttendedDays(@Param("student_id") Integer studentId);
    @Query(
            value = """
                    SELECT
                        SUM(CASE WHEN sa.status = 'Present' THEN 1 ELSE 0 END) AS present_count,
                        SUM(CASE WHEN sa.status = 'Absent' THEN 1 ELSE 0 END)  AS absent_count,
                        SUM(CASE WHEN sa.status = 'Late' THEN 1 ELSE 0 END)    AS late_count,
                        COUNT(*)                                               AS total_count
                    FROM
                        student_attendances sa
                    JOIN
                        attendances a ON sa.attendance_id = a.attendance_id
                    WHERE
                        a.attend_date = CURRENT_DATE
                    """,
            nativeQuery = true
    )
    Map<String, Object> getTodayAttendanceCounts();
}
