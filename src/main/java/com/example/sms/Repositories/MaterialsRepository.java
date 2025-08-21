package com.example.sms.Repositories;

import com.example.sms.Models.Materials;
import jakarta.persistence.Tuple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;

import java.util.List;
import java.util.Map;

public interface MaterialsRepository extends JpaRepository<Materials, Integer> {
    @Query(
            value = """
                        select
                            m1_0.material_id,
                            m1_0.description,
                            m1_0.title,
                            m1_0.material_file,
                            CASE WHEN m1_0.material IS NOT NULL THEN 'true' ELSE 'false' END as has_file,
                            gs1_0.grade_subject_id,
                            gs1_0.grade_id,
                            g1_0.grade_id,
                            g1_0.grade_name,
                            gs1_0.subject_id,
                            s1_0.subject_id,
                            s1_0.subject_name,
                            gs1_0.teacher_id,
                            t1_0.teacher_id,
                            t1_0.user_id,
                            u1_0.user_id,
                            u1_0.first_name,
                            u1_0.last_name,
                            u1_0.middle_name,
                            m1_0.grade_subject_id
                        from
                            materials m1_0
                        left join
                            grades_subjects gs1_0
                                on gs1_0.grade_subject_id=m1_0.grade_subject_id
                        left join
                            grades g1_0
                                on g1_0.grade_id=gs1_0.grade_id
                        left join
                            subjects s1_0
                                on s1_0.subject_id=gs1_0.subject_id
                        left join
                            teachers t1_0
                                on t1_0.teacher_id=gs1_0.teacher_id
                        left join
                            users u1_0
                                on u1_0.user_id=t1_0.user_id
                    """, nativeQuery = true
    )
    List<Map<String, Object>> getAll();
    
    @Query(
            value = """
                    SELECT
                        m.material_id,
                        m.title,
                        m.description,
                        m.material_file,
                        g.grade_id,
                        g.grade_name,
                        s.subject_id,
                        s.subject_name
                    FROM materials m
                    JOIN grades_subjects gs
                        ON m.grade_subject_id = gs.grade_subject_id
                    JOIN grades g
                        ON gs.grade_id = g.grade_id
                    JOIN subjects s
                        ON gs.subject_id = s.subject_id
                    WHERE g.grade_id = :grade_id
                      AND s.subject_id = :subject_id
                    ORDER BY m.material_id
                    """, nativeQuery = true
    )
    List<Map<String, Object>> getMaterialsByGradeAndSubject(
            @Param("grade_id") Integer gradeId,
            @Param("subject_id") Integer subjectId
    );
}
