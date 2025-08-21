package com.example.sms.Repositories;

import java.sql.Date;
import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.sms.Models.Attendance;

public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {
    @Query(value = """
    WITH absents AS (
                                       SELECT
                                           sa.student_id,
                                           a.attend_date,
                                           LAG(a.attend_date) OVER (PARTITION BY sa.student_id ORDER BY a.attend_date) AS prev_date
                                       FROM student_attendances sa
                                       JOIN attendances a ON a.attendance_id = sa.attendance_id
                                       WHERE sa.status = 'Absent'
                                   ),
                                   grouped_absents AS (
                                       SELECT
                                           student_id,
                                           attend_date,
                                           prev_date,
                                           CASE
                                               WHEN prev_date IS NULL OR attend_date != prev_date + INTERVAL '1 day' THEN 1
                                               ELSE 0
                                           END AS new_group
                                       FROM absents
                                   ),
                                   numbered_groups AS (
                                       SELECT
                                           student_id,
                                           attend_date,
                                           SUM(new_group) OVER (PARTITION BY student_id ORDER BY attend_date) AS group_number
                                       FROM grouped_absents
                                   ),
                                   group_counts AS (
                                       SELECT
                                           student_id,
                                           group_number,
                                           COUNT(*) AS group_size
                                       FROM numbered_groups
                                       GROUP BY student_id, group_number
                                   ),
                                   final_count AS (
                                       SELECT
                                           s.student_id,
                                           COUNT(*) FILTER (WHERE gc.group_size > 1) AS consecutive_absences,
                                           COUNT(*) FILTER (WHERE gc.group_size = 1) AS isolated_absences
                                       FROM group_counts gc
                                       JOIN students s ON s.student_id = gc.student_id
                                       GROUP BY s.student_id
                                   )
                                   SELECT
                                       s.student_id,
                                       CONCAT(u.first_name, ' ', COALESCE(u.middle_name, ''), ' ', u.last_name) AS student_name,
                                       g.grade_name,
                                       COALESCE(fc.consecutive_absences, 0) AS "Continues",
                                       COALESCE(fc.isolated_absences, 0) AS "Splitted"
                                   FROM students s
                                   JOIN users u ON u.user_id = s.user_id
                                   LEFT JOIN grades g ON g.grade_id = s.grade_id
                                   LEFT JOIN final_count fc ON fc.student_id = s.student_id
                                   ORDER BY s.student_id;
            
""", nativeQuery = true)
    List<Map<String, Object>> countOfAbsentAndAttendees();

    @Query(value = """
            SELECT
                status,
                COUNT(*) * 100.0 / SUM(COUNT(*)) OVER () AS percentage
            FROM student_attendances
            WHERE student_id = :studentId
            GROUP BY status
            """, nativeQuery = true)
    List<Map<String, Object>> getAttendancePercentageByStudentId(@Param("studentId") Integer studentId);

    @Query(value = """
            SELECT
                COUNT(DISTINCT sa.attendance_id) AS total_days,
                COUNT(*) FILTER (WHERE sa.status = 'Present') AS present_count,
                COUNT(*) FILTER (WHERE sa.status = 'Late') AS late_count,
                COUNT(*) FILTER (WHERE sa.status = 'Absent') AS absent_count
            FROM student_attendances sa
            WHERE sa.student_id = :studentId
            """, nativeQuery = true)
    Map<String, Object> getAttendanceStatsByStudentId(@Param("studentId") Integer studentId);
    @Query(
            value= """
                    WITH student_absence_dates AS (
                        -- Get all absence dates for each student
                        SELECT
                            s.student_id,
                            u.first_name || ' ' || u.last_name AS student_name,
                            sa.attendance_id,
                            a.attend_date,
                            -- Calculate the previous absence date for each student
                            LAG(a.attend_date) OVER (PARTITION BY s.student_id ORDER BY a.attend_date) AS prev_absent_date
                        FROM students s
                        JOIN users u ON s.user_id = u.user_id
                        JOIN student_attendances sa ON s.student_id = sa.student_id
                        JOIN attendances a ON sa.attendance_id = a.attendance_id
                        WHERE sa.status = 'Absent'
                    ),
                    
                    absence_groups AS (
                        -- Group consecutive absences
                        SELECT
                            student_id,
                            student_name,
                            attend_date,
                            -- Create groups of consecutive dates
                            SUM(CASE WHEN prev_absent_date IS NULL OR attend_date - prev_absent_date > 1
                                THEN 1 ELSE 0 END)
                            OVER (PARTITION BY student_id ORDER BY attend_date) AS group_id
                        FROM student_absence_dates
                    ),
                    
                    absence_stats AS (
                        -- Calculate statistics for each group
                        SELECT
                            student_id,
                            student_name,
                            group_id,
                            MIN(attend_date) AS group_start_date,
                            MAX(attend_date) AS group_end_date,
                            COUNT(*) AS days_in_group,
                            -- Mark if this is a single day (split absence) or consecutive
                            CASE WHEN COUNT(*) = 1 THEN 1 ELSE 0 END AS is_split_absence,
                            CASE WHEN COUNT(*) > 1 THEN COUNT(*) ELSE 0 END AS consecutive_days
                        FROM absence_groups
                        GROUP BY student_id, student_name, group_id
                    )
                    
                    -- Final result with aggregated statistics
                    SELECT
                        student_id,
                        student_name,
                        COUNT(*) AS total_absence_occurrences,
                        SUM(days_in_group) AS total_days_absent,
                        MAX(consecutive_days) AS max_consecutive_days_absent,
                        SUM(is_split_absence) AS total_split_days_absent,
                        -- List all absence periods for reference
                        STRING_AGG(
                            CASE
                                WHEN group_start_date = group_end_date THEN
                                    TO_CHAR(group_start_date, 'YYYY-MM-DD')
                                ELSE
                                    TO_CHAR(group_start_date, 'YYYY-MM-DD') || ' to ' || TO_CHAR(group_end_date, 'YYYY-MM-DD')
                            END,
                            ', ' ORDER BY group_start_date
                        ) AS absence_periods
                    FROM absence_stats
                    GROUP BY student_id, student_name
                    ORDER BY total_days_absent DESC
                    """, nativeQuery = true
    )
    List<Map<String, Object>> AbsenceDays();
    @Query(
            value = """
                    SELECT
                        g.grade_name,
                        s.type AS session_type,
                        a.attend_date,
                        COUNT(CASE WHEN sa.status = 'Present' THEN 1 END) AS present_count,
                        COUNT(CASE WHEN sa.status = 'Absent' THEN 1 END) AS absent_count,
                        COUNT(CASE WHEN sa.status = 'Late' THEN 1 END) AS late_count,
                        COUNT(*) AS total_students
                    FROM
                        attendances a
                    JOIN
                        student_attendances sa ON a.attendance_id = sa.attendance_id
                    JOIN
                        sessions s ON a.session_id = s.session_id
                    JOIN
                        classes c ON s.class_id = c.class_id
                    JOIN
                        grades g ON c.grade_id = g.grade_id
                    WHERE
                        a.attend_date BETWEEN :start_date AND :end_date  -- Replace with your date range
                    GROUP BY
                        g.grade_name, s.type, a.attend_date
                    ORDER BY
                        g.grade_name, s.type, a.attend_date
                    """, nativeQuery = true
    )
    List<Map<String, Object>> getAttendanceGrades(
            @Param("start_date") Date startDate,
            @Param("end_date") Date endDate
    );
    @Query(
            value = """
                    SELECT
                              a.*
                          FROM
                              attendances a
                          JOIN
                              sessions s ON a.session_id = s.session_id
                          JOIN
                              grades_subjects gs ON s.grade_subject_id = gs.grade_subject_id
                          JOIN
                              subjects sub ON gs.subject_id = sub.subject_id
                          JOIN
                              grades g ON gs.grade_id = g.grade_id
                          JOIN
                              classes c ON s.class_id = c.class_id
                          JOIN
                              teachers t ON gs.teacher_id = t.teacher_id
                          JOIN
                              users u ON t.user_id = u.user_id
                          WHERE
                              t.user_id = :teacher_id
                          ORDER BY
                              s.session_date DESC
                    """, nativeQuery = true
    )
    List<Attendance> findByTeacherId(@Param("teacher_id") Integer teacherId);
    @Query(
            value = """
                    SELECT
                              a.*
                          FROM
                              attendances a
                          JOIN
                              sessions s ON a.session_id = s.session_id
                          JOIN
                              grades_subjects gs ON s.grade_subject_id = gs.grade_subject_id
                          JOIN
                              teachers t ON gs.teacher_id = t.teacher_id
                          WHERE
                              t.teacher_id = :teacher_id
                          ORDER BY
                              s.session_date DESC
                    """, nativeQuery = true
    )
    List<Attendance> findByTeacherEntityId(@Param("teacher_id") Integer teacherId);
    @Query(value = """
            SELECT a.*
            FROM attendances a
            JOIN sessions s ON a.session_id = s.session_id
            WHERE s.class_id = :class_id
            """, nativeQuery = true)
    List<Attendance> getAttendanceIdByClass(@Param("class_id") Integer classId);
    @Query(value = """
SELECT a.*
FROM attendances a
JOIN sessions s ON a.session_id = s.session_id
JOIN grades_subjects gs ON s.grade_subject_id = gs.grade_subject_id
WHERE gs.subject_id = :subject_id
            """, nativeQuery = true)
    List<Attendance> getAttendanceIdBySubjectId(@Param("subject_id") Integer classId);
    @Query(
            value = """
                    WITH month_days AS (
                                                       SELECT
                                                           CAST(date_trunc('month', CURRENT_DATE) AS date) + i AS day
                                                       FROM generate_series(
                                                           0,
                                                           CAST(EXTRACT(DAY FROM (date_trunc('month', CURRENT_DATE) + interval '1 month - 1 day')) AS int) - 1
                                                       ) AS i
                                                   ),
                                                   working_days AS (
                                                       SELECT COUNT(*) AS total_working_days
                                                       FROM month_days
                                                       WHERE EXTRACT(ISODOW FROM day) NOT IN (5, 6) -- 5=Friday, 6=Saturday
                                                   ),
                                                   attendance_counts AS (
                                                       SELECT
                                                           COUNT(CASE WHEN sa.status = 'Present' THEN 1 END) AS attended_days,
                                                           COUNT(CASE WHEN sa.status = 'Absent' THEN 1 END) AS absent_days
                                                       FROM attendances a
                                                       JOIN student_attendances sa
                                                           ON sa.attendance_id = a.attendance_id
                                                       WHERE sa.student_id = :student_id
                                                         AND date_trunc('month', a.attend_date) = date_trunc('month', CURRENT_DATE)
                                                   )
                                                   SELECT
                                                       wd.total_working_days,
                                                       ac.attended_days,
                                                       ac.absent_days
                                                   FROM working_days wd
                                                   CROSS JOIN attendance_counts ac;
                    
                    """, nativeQuery = true
    )
    List<Map<String, Object>> getAttendanceRecords(@Param("student_id") Integer studentId);


}
