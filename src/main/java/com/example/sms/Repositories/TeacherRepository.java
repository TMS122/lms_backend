package com.example.sms.Repositories;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.example.sms.Models.Student;
import com.example.sms.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.sms.Models.Teacher;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TeacherRepository extends JpaRepository<Teacher, Integer>{
     boolean existsByUser_UserId(Integer userId);
    Optional<Teacher> findByUser_UserId(Integer userId);   

    @Query(
            value = """
                    WITH teacher_classes AS (
                        SELECT
                            c.class_id,
                            c.class_name,
                            g.grade_id,
                            g.grade_name,
                            gs.grade_subject_id
                        FROM classes c
                        JOIN grades g ON c.grade_id = g.grade_id
                        JOIN grades_subjects gs ON g.grade_id = gs.grade_id
                        JOIN teachers t ON gs.teacher_id = t.teacher_id
                        WHERE t.teacher_id = :teacher_id  -- Parameter for specific teacher
                    ),
                    class_attendance AS (
                        SELECT
                            tc.class_id,
                            tc.class_name,
                            tc.grade_name,
                            COUNT(sa.student_attendance_id) AS total_attendance_records,
                            SUM(CASE WHEN sa.status = 'Present' THEN 1 ELSE 0 END) AS present_count,
                            ROUND(SUM(CASE WHEN sa.status = 'Present' THEN 1 ELSE 0 END) * 100.0 /
                                NULLIF(COUNT(sa.student_attendance_id), 0), 2) AS attendance_percentage
                        FROM teacher_classes tc
                        JOIN sessions sess ON tc.grade_subject_id = sess.grade_subject_id
                        JOIN attendances a ON sess.session_id = a.session_id
                        JOIN student_attendances sa ON a.attendance_id = sa.attendance_id
                        GROUP BY tc.class_id, tc.class_name, tc.grade_name
                    ),
                    class_grades AS (
                        SELECT
                            tc.class_id,
                            AVG(d.degree) AS average_grade,
                            COUNT(d.degree_id) AS grade_count
                        FROM teacher_classes tc
                        JOIN grades_subjects gs ON tc.grade_subject_id = gs.grade_subject_id
                        JOIN exams e ON gs.grade_subject_id = e.grade_subject_id
                        JOIN degrees d ON e.exam_id = d.reference_id AND d.type = 'Exam'
                        JOIN students s ON d.student_id = s.student_id
                        WHERE s.class_id = tc.class_id
                        GROUP BY tc.class_id
                    ),
                    assignment_grades AS (
                        SELECT
                            tc.class_id,
                            AVG(asub.score) AS average_assignment_score,
                            COUNT(asub.submission_id) AS assignment_count
                        FROM teacher_classes tc
                        JOIN assignments a ON tc.grade_subject_id = a.grade_subject_id
                        JOIN assignment_submissions asub ON a.assignment_id = asub.assignment_id
                        JOIN students s ON asub.student_id = s.student_id
                        WHERE s.class_id = tc.class_id
                        AND asub.status = 'Submitted'
                        GROUP BY tc.class_id
                    )
                    SELECT
                        tc.class_id,
                        tc.class_name,
                        ROUND(
                            (COALESCE(ca.attendance_percentage, 0) * 0.3 +
                             COALESCE(cg.average_grade, 0) * 0.5 +
                             COALESCE(ag.average_assignment_score, 0) * 0.2),
                        2) AS performance_score
                    FROM teacher_classes tc
                    LEFT JOIN class_attendance ca ON tc.class_id = ca.class_id
                    LEFT JOIN class_grades cg ON tc.class_id = cg.class_id
                    LEFT JOIN assignment_grades ag ON tc.class_id = ag.class_id
                    ORDER BY performance_score DESC;
                    
                    """, nativeQuery = true
    )
    List<Map<String, Object>> classPerformance(@Param("teacher_id") Integer teacherId);
    @Query(
            value = """
                    SELECT
                        COUNT(DISTINCT s.student_id) AS student_count
                    FROM
                        students s
                    JOIN
                        classes c ON s.class_id = c.class_id
                    JOIN
                        grades_subjects gs ON c.grade_id = gs.grade_id
                    JOIN
                        teachers t ON gs.teacher_id = t.teacher_id
                    WHERE
                        t.teacher_id = :teacher_id
                    """, nativeQuery = true
    )
    Optional<Integer> studentsCount(@Param("teacher_id") Integer teacherId);
    @Query(
            value = """
                    SELECT COUNT(DISTINCT gs.subject_id) AS subjects_taught_count
                    FROM grades_subjects gs
                    JOIN teachers t ON gs.teacher_id = t.teacher_id
                    WHERE t.teacher_id = :teacher_id
                    """, nativeQuery = true
    )
    Optional<Integer> subjectsCount(@Param("teacher_id") Integer teacherId);
    @Query(
            value = """
                    SELECT COUNT(a.assignment_id) AS assignments_posted_count
                    FROM assignments a
                    JOIN grades_subjects gs ON a.grade_subject_id = gs.grade_subject_id
                    JOIN teachers t ON gs.teacher_id = t.teacher_id
                    WHERE t.teacher_id = :teacher_id
                    """, nativeQuery = true
    )
    Optional<Integer> assignmentsCount(@Param("teacher_id") Integer teacherId);
    @Query(
            value = """
                    WITH student_monthly AS (
                        SELECT
                            st.student_id,
                            st.class_id,
                            DATE_TRUNC('month', sess.session_date) AS month,
                            AVG(CASE WHEN sa.status = 'Present' THEN 1.0 ELSE 0 END) AS attendance_rate,
                            AVG(d.degree) AS avg_grade,
                            AVG(asub.score) AS avg_assignment
                        FROM classes c
                        JOIN grades g ON c.grade_id = g.grade_id
                        JOIN grades_subjects gs ON g.grade_id = gs.grade_id
                        JOIN teachers t ON gs.teacher_id = t.teacher_id
                        LEFT JOIN students st ON c.class_id = st.class_id
                        LEFT JOIN student_attendances sa ON st.student_id = sa.student_id
                        LEFT JOIN attendances a ON sa.attendance_id = a.attendance_id
                        LEFT JOIN sessions sess ON a.session_id = sess.session_id
                        LEFT JOIN degrees d ON st.student_id = d.student_id AND d.type = 'Exam'
                        LEFT JOIN assignment_submissions asub ON st.student_id = asub.student_id
                          AND t.teacher_id = :teacher_id
                        GROUP BY st.student_id, st.class_id, DATE_TRUNC('month', sess.session_date)
                    ),
                    class_monthly AS (
                        SELECT
                            c.class_id,
                            c.class_name,
                            g.grade_name,
                            sm.month,
                            AVG(sm.attendance_rate) * 100 AS attendance_percentage,
                            AVG(sm.avg_grade) AS avg_grade_percentage,
                            AVG(sm.avg_assignment) AS avg_assignment_score,
                            (AVG(sm.attendance_rate) * 0.3 + AVG(sm.avg_grade) * 0.5 + AVG(sm.avg_assignment) * 0.2) AS performance_score
                        FROM student_monthly sm
                        JOIN classes c ON sm.class_id = c.class_id
                        JOIN grades g ON c.grade_id = g.grade_id
                        GROUP BY c.class_id, c.class_name, g.grade_name, sm.month
                    ),
                    with_improvement AS (
                        SELECT
                            class_id,
                            class_name,
                            grade_name,
                            month,
                            ROUND(attendance_percentage, 2) AS attendance_percentage,
                            ROUND(avg_grade_percentage, 2) AS avg_grade_percentage,
                            ROUND(avg_assignment_score, 2) AS avg_assignment_score,
                            ROUND(performance_score, 2) AS performance_score,
                            ROUND(
                                performance_score - COALESCE(
                                    LAG(performance_score) OVER (PARTITION BY class_id ORDER BY month),
                                    0
                                ),
                                2
                            ) AS improvement_score
                        FROM class_monthly
                    ),
                    class_performance AS (
                        -- latest month per class
                        SELECT DISTINCT ON (class_id)
                            class_id,
                            class_name,
                            grade_name,
                            attendance_percentage,
                            avg_grade_percentage,
                            avg_assignment_score,
                            performance_score,
                            improvement_score
                        FROM with_improvement
                        ORDER BY class_id, month DESC
                    )
                    SELECT
                        'Top Performing' AS performance_category,
                        class_id,
                        class_name,
                        grade_name,
                        performance_score AS percentage
                    FROM (
                        SELECT *, ROW_NUMBER() OVER (ORDER BY performance_score DESC) AS rank
                        FROM class_performance
                        WHERE performance_score IS NOT NULL
                    ) ranked
                    WHERE rank = 1
                    
                    UNION ALL
                    
                    SELECT
                        'Most Improved' AS performance_category,
                        class_id,
                        class_name,
                        grade_name,
                        improvement_score AS percentage
                    FROM (
                        SELECT *, ROW_NUMBER() OVER (ORDER BY improvement_score DESC) AS rank
                        FROM class_performance
                        WHERE improvement_score IS NOT NULL AND improvement_score > 0
                    ) ranked
                    WHERE rank = 1
                    
                    UNION ALL
                    
                    SELECT
                        'Attention Needed' AS performance_category,
                        class_id,
                        class_name,
                        grade_name,
                        performance_score AS percentage
                    FROM (
                        SELECT *, ROW_NUMBER() OVER (ORDER BY performance_score ASC) AS rank
                        FROM class_performance
                        WHERE performance_score IS NOT NULL
                    ) ranked
                    WHERE rank = 1
                    """, nativeQuery = true
    )
    List<Map<String, Object>> classNotes(@Param("teacher_id") Integer teacherId);
    @Query(
            value = """
                    SELECT
                                                                                  u.user_id        AS userId,
                                                                                  u.first_name     AS firstName,
                                                                                  u.middle_name    AS middleName,
                                                                                  u.last_name      AS lastName,
                                                                                  u.gender         AS gender,
                                                                                  u.birth_date     AS birthDate,
                                                                                  u.phone_number   AS phoneNumber,
                                                                                  g.grade_name     AS gradeName,
                                                                                  c.class_name     AS className
                    
                                                                              FROM
                                                                                  students s
                                                                              JOIN
                                                                                  users u ON s.user_id = u.user_id
                                                                              JOIN
                                                                                  classes c ON s.class_id = c.class_id
                                                                              JOIN
                                                                                  grades g ON s.grade_id = g.grade_id
                                                                              JOIN
                                                                                  grades_subjects gs ON g.grade_id = gs.grade_id
                                                                              JOIN
                                                                                  subjects sub ON gs.subject_id = sub.subject_id
                                                                              JOIN
                                                                                  teachers t ON gs.teacher_id = t.teacher_id
                                                                              JOIN
                                                                                  users teacher_user ON t.user_id = teacher_user.user_id
                                                                              WHERE
                                                                                  teacher_user.user_id = :user_id
                                                                              ORDER BY
                                                                                  g.grade_name, c.class_name, u.last_name, u.first_name
                    """, nativeQuery = true
    )
    List<Map<String, Object>> getStudents(@Param("user_id") Integer teacherId);
    @Query(
            value = """
                    SELECT DISTINCT
    c.class_id     AS classId,
    c.class_name   AS className,
    g.grade_id     AS gradeId,
    g.grade_name   AS gradeName,
    COUNT(DISTINCT s.student_id) AS studentCount

                    FROM
                        classes c
                    JOIN
                        grades g ON c.grade_id = g.grade_id
                    JOIN
                        students s ON s.class_id = c.class_id
                    JOIN
                        grades_subjects gs ON g.grade_id = gs.grade_id
                    JOIN
                        teachers t ON gs.teacher_id = t.teacher_id
                    JOIN
                        users u ON t.user_id = u.user_id
                    WHERE
                        u.user_id = :user_id
                    GROUP BY
                        c.class_id, c.class_name, g.grade_id, g.grade_name
                    ORDER BY
                        g.grade_name, c.class_name
                    """, nativeQuery = true
    )
    List<Map<String, Object>> getClasses(@Param("user_id") Integer userId);

    @Query(
            value = """
                    SELECT DISTINCT
                        sub.subject_id AS subjectId,
                        sub.subject_name AS subjectName
                    FROM
                        subjects sub
                    JOIN
                        grades_subjects gs ON sub.subject_id = gs.subject_id
                    JOIN
                        grades g ON gs.grade_id = g.grade_id
                    JOIN
                        teachers t ON gs.teacher_id = t.teacher_id
                    JOIN
                        users u ON t.user_id = u.user_id
                    LEFT JOIN
                        students s ON s.grade_id = g.grade_id
                    WHERE
                        u.user_id = :user_id
                    GROUP BY
                        sub.subject_id, sub.subject_name, g.grade_id, g.grade_name
                    ORDER BY
                     sub.subject_name
                    """, nativeQuery = true
    )
    List<Map<String, Object>> getSubjects(@Param("user_id") Integer userId);
    @Query(
            value = """
                    SELECT
                        a.assignment_id,
                        a.title,
                        a.subtitle,
                        a.description,
                        a.deadline,
                        a.status,
                        a.max_score,
                        s.student_id,
                        u.first_name || ' ' || u.last_name AS student_name,
                        sub.submission_id,
                        sub.submit_at,
                        sub.status AS submission_status
                    FROM assignments a
                    JOIN grades_subjects gs
                        ON a.grade_subject_id = gs.grade_subject_id
                    JOIN teachers t
                        ON gs.teacher_id = t.teacher_id
                    JOIN assignment_submissions sub
                        ON a.assignment_id = sub.assignment_id
                    JOIN students s
                        ON sub.student_id = s.student_id
                    JOIN users u
                        ON s.user_id = u.user_id
                    WHERE t.user_id = :user_id
                      AND sub.score IS NULL
                    ORDER BY a.deadline ASC, student_name;
                    """, nativeQuery = true
    )
    List<Map<String, Object>> getPendingAssignments(@Param("user_id") Integer userId);
    @Query(
            value = """
                    SELECT u.first_name, u.gender
                    FROM teachers t
                    JOIN users u ON u.user_id = t.user_id
                    WHERE t.user_id = :user_id
                    """, nativeQuery = true
    )
    List<Map<String, Object>> getTeacherFirstName(@Param("user_id") Integer userId);
}

