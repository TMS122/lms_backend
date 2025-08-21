package com.example.sms.Repositories;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.sms.Models.Assignment;

public interface AssignmentRepository extends JpaRepository<Assignment, Integer> {
    @Query(value = """
                SELECT * FROM assignments
            WHERE status ILIKE CONCAT('%', :status, '%')
                """, nativeQuery = true)
    List<Assignment> getAssignmentsByStatus(@Param("status") String status);

    @Query(value = """
    SELECT a.*
    FROM assignments a
    JOIN grades_subjects gs ON a.grade_subject_id = gs.grade_subject_id
    JOIN students s ON gs.grade_id = s.grade_id
    WHERE s.student_id = :studentId
      AND a.deadline < NOW()
    """, nativeQuery = true)
List<Assignment> findOverdueAssignmentsByStudentId(@Param("studentId") Integer studentId);

    @Query(
            value = """
                    SELECT
                        a.assignment_id AS assignmentId,
                        a.title,
                        a.deadline,
                        s.subject_name AS subject,
                        CASE
                            WHEN a.deadline < CURRENT_TIMESTAMP THEN 'Overdue'
                            WHEN a.deadline <= CURRENT_TIMESTAMP + INTERVAL '3 days' THEN 'Urgent'
                            ELSE 'Pending'
                        END AS status
                    FROM
                        assignments a
                    JOIN
                        grades_subjects gs ON a.grade_subject_id = gs.grade_subject_id
                    JOIN
                        subjects s ON gs.subject_id = s.subject_id
                    JOIN
                        grades g ON gs.grade_id = g.grade_id
                    JOIN
                        students st ON st.grade_id = g.grade_id
                    LEFT JOIN
                        classes c ON st.class_id = c.class_id
                    LEFT JOIN
                        assignment_submissions sub ON a.assignment_id = sub.assignment_id
                        AND sub.student_id = st.student_id
                    WHERE
                        st.student_id = :student_id
                        AND sub.submission_id IS NULL  -- Only unsubmitted assignments
                        AND a.deadline > CURRENT_TIMESTAMP - INTERVAL '1 month'  -- Recent assignments only
                    ORDER BY
                        a.deadline ASC;
                    """, nativeQuery = true
    )
List<Map<String, Object>> getPendingAssignments(@Param("student_id") Integer studentId);
    @Query(value = """
            SELECT
                a.assignment_id,
                a.title,
                a.subtitle,
                a.description,
                a.deadline,
                a.status,
                a.max_score,
                g.grade_id,
                g.grade_name,
                s.subject_id,
                s.subject_name
            FROM assignments a
            JOIN grades_subjects gs
                ON a.grade_subject_id = gs.grade_subject_id
            JOIN grades g
                ON gs.grade_id = g.grade_id
            JOIN subjects s
                ON gs.subject_id = s.subject_id
            WHERE g.grade_id = :grade_id
              AND s.subject_id = :subject_id
            ORDER BY a.deadline;
            
            """, nativeQuery = true)
    List<Map<String, Object>> getAssignmentsByGradeAndSubject(
            @Param("grade_id") Integer gradeId,
            @Param("subject_id") Integer subjectId
    );
}
