package com.example.sms.Repositories;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.sms.Models.Exam;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;

public interface ExamRepository extends JpaRepository<Exam, Integer> {
    @Query(
            value = """
                    SELECT
                        COUNT(e.exam_id) AS upcoming_exams_count
                    FROM
                        exams e
                    JOIN
                        grades_subjects gs ON e.grade_subject_id = gs.grade_subject_id
                    JOIN
                        students st ON st.grade_id = gs.grade_id
                    JOIN
                        users u ON st.user_id = u.user_id
                    WHERE
                        e.exam_date >= CURRENT_DATE;
                    """, nativeQuery = true
    )
    Integer getUpcomingExams();

}
