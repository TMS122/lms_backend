package com.example.sms.Repositories;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.sms.Models.Degree;

public interface DegreeRepository extends JpaRepository<Degree, Integer> {

    @Query(value = """
    SELECT d.*
    FROM degrees d
    JOIN exams e ON d.exam_id = e.exam_id
    WHERE d.student_id = :studentId
    ORDER BY e.exam_date DESC
    LIMIT 10
    """, nativeQuery = true)
List<Degree> findRecentDegreesByStudentId(@Param("studentId") Integer studentId);

List<Degree> findByStudentStudentId(int StudentId);

    @Query(
            value = """
                    SELECT
                        d.degree AS degree,
                        d.degree_id AS degreeId,
                        d.reference_id AS referenceId,
                        d.value AS value,
                        d.student_id AS studentId,
                        d.type AS type,
                        COALESCE(sub_exam.subject_name, sub_ass.subject_name) AS subject_name
                    FROM degrees d
                    LEFT JOIN exams e
                        ON d.type = 'Exam' AND e.exam_id = d.reference_id
                    LEFT JOIN grades_subjects gs_exam
                        ON e.grade_subject_id = gs_exam.grade_subject_id
                    LEFT JOIN subjects sub_exam
                        ON gs_exam.subject_id = sub_exam.subject_id
                    LEFT JOIN assignments a
                        ON d.type = 'Assignment' AND a.assignment_id = d.reference_id
                    LEFT JOIN grades_subjects gs_ass
                        ON a.grade_subject_id = gs_ass.grade_subject_id
                    LEFT JOIN subjects sub_ass
                        ON gs_ass.subject_id = sub_ass.subject_id
                    WHERE d.student_id = :student_id
                    """, nativeQuery = true
    )
    List<Map<String, Object>> getRecentDegreesMobile(@Param("student_id") Integer studentId);
    @Query(
            value = """
                    WITH student_degrees AS (
                        SELECT
                            d.degree_id,
                            d.reference_id,
                            d.student_id,
                            d.degree,
                            d.type,
                            d.value,
                            CASE
                                WHEN d.type = 'Exam' THEN e.exam_name
                                WHEN d.type = 'Assignment' THEN a.title
                                WHEN d.type = 'Project' THEN p.project_name
                            END AS task_name,
                            CASE
                                WHEN d.type = 'Exam' THEN e.max_degree
                                WHEN d.type = 'Assignment' THEN a.max_score
                                WHEN d.type = 'Project' THEN NULL -- Adjust if projects have max scores
                            END AS max_possible_degree,
                            gs.grade_subject_id,
                            gs.grade_id,
                            gs.subject_id,
                            sub.subject_name,
                            gr.grade_name,
                            u.user_id,
                            u.first_name || ' ' || u.last_name AS student_name
                        FROM degrees d
                        LEFT JOIN exams e ON d.type = 'Exam' AND d.reference_id = e.exam_id
                        LEFT JOIN assignments a ON d.type = 'Assignment' AND d.reference_id = a.assignment_id
                        LEFT JOIN projects p ON d.type = 'Project' AND d.reference_id = p.project_id
                        JOIN grades_subjects gs ON
                            (d.type = 'Exam' AND e.grade_subject_id = gs.grade_subject_id) OR
                            (d.type = 'Assignment' AND a.grade_subject_id = gs.grade_subject_id) OR
                            (d.type = 'Project' AND p.grade_subject_id = gs.grade_subject_id)
                        JOIN subjects sub ON gs.subject_id = sub.subject_id
                        JOIN grades gr ON gs.grade_id = gr.grade_id
                        JOIN students st ON d.student_id = st.student_id
                        JOIN users u ON st.user_id = u.user_id
                        WHERE d.student_id = :student_id  -- Parameter for specific student
                    )
                    SELECT
                        subject_id AS subjectId,
                        subject_name AS subjectName,
                        grade_id AS gradeId,
                        grade_name AS gradeName,
                        SUM(degree) AS totalDegree,
                        jsonb_agg(
                            jsonb_build_object(
                                'taskId', reference_id,
                                'taskType', type,
                                'taskName', task_name,
                                'degree', degree,
                                'value', value,
                                'maxDegree', max_possible_degree
                            )
                        ) AS tasks
                    FROM student_degrees
                    GROUP BY subject_id, subject_name, grade_id, grade_name
                    ORDER BY subject_name
                    """, nativeQuery = true
    )
    List<Map<String, Object>> getDegreesForStudent(@Param("student_id") Integer studentId);
    @Query(
            value = """
                    SELECT
                        d.degree_id,
                        d.degree,
                        d.type,
                        d.value,
                        subj.subject_id,
                        subj.subject_name
                    FROM degrees d
                    JOIN students s
                        ON d.student_id = s.student_id
                    JOIN users u
                        ON s.user_id = u.user_id
                    JOIN grades_subjects gs
                        ON (
                            (d.type = 'Exam' AND gs.grade_subject_id = (SELECT e.grade_subject_id FROM exams e WHERE e.exam_id = d.reference_id))
                            OR
                            (d.type = 'Assignment' AND gs.grade_subject_id = (SELECT a.grade_subject_id FROM assignments a WHERE a.assignment_id = d.reference_id))
                            OR
                            (d.type = 'Project' AND gs.grade_subject_id = (SELECT a.grade_subject_id FROM assignments a WHERE a.assignment_id = d.reference_id))

                        )
                    JOIN subjects subj
                        ON gs.subject_id = subj.subject_id
                    WHERE u.user_id = :userId
                      AND subj.subject_id = :subjectId
                    """, nativeQuery = true
    )
    List<Map<String, Object>> getDegreesByStudentAndSubjectID(
            @Param("userId") Integer userId,
            @Param("subjectId") Integer subjectId
    );
}
