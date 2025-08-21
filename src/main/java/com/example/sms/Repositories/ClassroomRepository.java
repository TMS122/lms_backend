package com.example.sms.Repositories;

import com.example.sms.Models.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface ClassroomRepository extends JpaRepository<SchoolClass, Integer> {
    @Query(
            value= """
                    SELECT
                        CONCAT(c.class_name, ' - ', s.subject_name) AS class_and_subject,
                        COUNT(DISTINCT st.student_id) || ' Students' AS student_count,
                        STRING_AGG(DISTINCT tt.day_of_week, ', ' ORDER BY
                            CASE tt.day_of_week
                                WHEN 'Mon' THEN 1
                                WHEN 'Tue' THEN 2
                                WHEN 'Wed' THEN 3
                                WHEN 'Thu' THEN 4
                                WHEN 'Fri' THEN 5
                                WHEN 'Sat' THEN 6
                                WHEN 'Sun' THEN 7
                            END
                        ) AS days,
                        l.location_name
                    FROM teachers t
                    JOIN grades_subjects gs
                        ON t.teacher_id = gs.teacher_id
                    JOIN subjects s
                        ON gs.subject_id = s.subject_id
                    JOIN time_table tt
                        ON gs.grade_subject_id = tt.grade_subject_id
                    JOIN classes c
                        ON tt.class_id = c.class_id
                    LEFT JOIN students st
                        ON c.class_id = st.class_id
                    LEFT JOIN locations l
                        ON c.location_id = l.location_id
                    WHERE t.user_id = :user_id
                    GROUP BY c.class_name, s.subject_name, l.location_name
                    
                    """, nativeQuery = true
    )
    List<Map<String, Object>> getClassByTeacherID(@Param("user_id") Integer userId);
    @Query(
            value = """
                    SELECT
                        st.student_id,
                        CONCAT(u.first_name, ' ', COALESCE(u.middle_name || ' ', ''), u.last_name) AS student_name,
                        ROUND(
                            (COUNT(CASE WHEN sa.status = 'Present' THEN 1 END) * 100.0) / NULLIF(COUNT(sa.status), 0)
                        , 2) AS attendance_percentage,
                        CASE
                            WHEN (COUNT(CASE WHEN sa.status = 'Present' THEN 1 END) * 100.0) / NULLIF(COUNT(sa.status), 0) >= 75
                                THEN 'Good'
                            ELSE 'Needs Improvement'
                        END AS status
                    FROM students st
                    JOIN users u
                        ON st.user_id = u.user_id
                    LEFT JOIN student_attendances sa
                        ON st.student_id = sa.student_id
                    LEFT JOIN attendances a
                        ON sa.attendance_id = a.attendance_id
                    LEFT JOIN sessions se
                        ON a.session_id = se.session_id
                    WHERE st.class_id = :class_id
                    GROUP BY st.student_id, u.first_name, u.middle_name, u.last_name
                    ORDER BY u.last_name, u.first_name
                    """, nativeQuery = true
    )
    List<Map<String, Object>> findStudentsByClassId(@Param("class_id") Integer classID);
}
