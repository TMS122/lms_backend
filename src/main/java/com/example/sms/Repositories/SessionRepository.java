package com.example.sms.Repositories;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.sms.Models.Session;
import org.springframework.security.core.parameters.P;

public interface SessionRepository extends JpaRepository<Session, Integer> {

    @Query(value = """
    SELECT sub.subject_name AS subjectName, 
           tslot.start_time AS startTime
    FROM sessions s
    JOIN time_table tt ON s.time_table_id = tt.time
    JOIN time_slots tslot ON tt.time = tslot.time_slot_id
    JOIN grades_subjects gs ON s.grade_subject_id = gs.grade_subject_id
    JOIN subjects sub ON gs.subject_id = sub.subject_id
    JOIN students st ON gs.grade_id = st.grade_id
    WHERE st.student_id = :studentId
    """, nativeQuery = true)
    List<Map<String, Object>> findTodaySessionsByStudentId(@Param("studentId") Integer studentId);


    @Query(
            value = """
                    SELECT
                        s.session_id,
                        ts.start_time,
                        ts.end_time,
                        g.grade_name AS grade,
                        c.class_name AS class,
                        s.status,
                        loc.location_name AS location,
                        (SELECT COUNT(*) FROM students st WHERE st.class_id = c.class_id) AS student_count
                    FROM
                        sessions s
                    JOIN
                        grades_subjects gs ON s.grade_subject_id = gs.grade_subject_id
                    JOIN
                        teachers t ON gs.teacher_id = t.teacher_id
                    JOIN
                        users u ON t.user_id = u.user_id
                    JOIN
                        classes c ON s.class_id = c.class_id
                    JOIN
                        grades g ON c.grade_id = g.grade_id
                    LEFT JOIN
                        time_table tt ON s.time_table_id = tt.time_table_id
                    LEFT JOIN
                        time_slots ts ON tt.time = ts.time_slot_id
                    LEFT JOIN
                        locations loc ON tt.location_id = loc.location_id
                    WHERE
                        u.user_id = :teacherId
                        AND s.session_date = CURRENT_DATE
                    ORDER BY
                        ts.start_time ASC;
                    """, nativeQuery = true
    )
List<Map<String, Object>> findTodaySessionsByTeacherId(@Param("teacherId") Integer teacherId);

    @Query(
            value = """
                    SELECT s.*
                    FROM sessions s
                    JOIN grades_subjects gs ON s.grade_subject_id = gs.grade_subject_id
                    JOIN teachers t ON gs.teacher_id = t.teacher_id
                    JOIN users u ON t.user_id = u.user_id
                    WHERE u.user_id = :teacherId
                      AND NOT EXISTS (
                          SELECT 1 FROM attendances a WHERE a.session_id = s.session_id
                      )
                    ORDER BY s.session_date DESC
                    """,
            nativeQuery = true
    )
    List<Session> findSessionsWithoutAttendanceByTeacherUserId(@Param("teacherId") Integer teacherId);
}
