package com.example.sms.Repositories;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.sms.Models.Certificate;

public interface CertificateRepository extends JpaRepository<Certificate, Integer> {
    
    // Find certificate by student ID
    Optional<Certificate> findByStudentStudentId(Integer studentId);
    
    // Find certificates by status
    List<Certificate> findByStatus(String status);
    
    // Find certificates by status ordered by creation date
    List<Certificate> findByStatusOrderByCreatedAtDesc(String status);
    
    // Check if certificate exists for student
    boolean existsByStudentStudentId(Integer studentId);
    
    // Get certificate statistics by status
    @Query(value = """
        SELECT 
            status,
            COUNT(*) as count,
            ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM certificates), 2) as percentage
        FROM certificates 
        GROUP BY status
        ORDER BY count DESC
        """, nativeQuery = true)
    List<Map<String, Object>> getCertificateStatistics();
    
    // Get certificates with student details
    @Query(value = """
        SELECT 
            c.certificate_id,
            c.status,
            c.created_at,
            u.first_name,
            u.last_name,
            u.email,
            g.grade_name,
            sc.class_name
        FROM certificates c
        JOIN students s ON c.student_id = s.student_id
        JOIN users u ON s.user_id = u.user_id
        LEFT JOIN grades g ON s.grade_id = g.grade_id
        LEFT JOIN school_classes sc ON s.class_id = sc.class_id
        ORDER BY c.created_at DESC
        """, nativeQuery = true)
    List<Map<String, Object>> getCertificatesWithStudentDetails();
    
    // Get certificates by grade
    @Query(value = """
        SELECT 
            c.certificate_id,
            c.status,
            c.created_at,
            u.first_name,
            u.last_name,
            g.grade_name
        FROM certificates c
        JOIN students s ON c.student_id = s.student_id
        JOIN users u ON s.user_id = u.user_id
        JOIN grades g ON s.grade_id = g.grade_id
        WHERE g.grade_id = :gradeId
        ORDER BY c.created_at DESC
        """, nativeQuery = true)
    List<Map<String, Object>> getCertificatesByGrade(@Param("gradeId") Integer gradeId);
    
    // Get pending certificates count
    @Query(value = """
        SELECT COUNT(*) 
        FROM certificates 
        WHERE status = 'Pending'
        """, nativeQuery = true)
    Integer getPendingCertificatesCount();
    
    // Get certificates created in date range
    @Query(value = """
        SELECT 
            c.certificate_id,
            c.status,
            c.created_at,
            u.first_name,
            u.last_name,
            u.email
        FROM certificates c
        JOIN students s ON c.student_id = s.student_id
        JOIN users u ON s.user_id = u.user_id
        WHERE c.created_at BETWEEN :startDate AND :endDate
        ORDER BY c.created_at DESC
        """, nativeQuery = true)
    List<Map<String, Object>> getCertificatesByDateRange(
        @Param("startDate") String startDate, 
        @Param("endDate") String endDate
    );
    
    // Get monthly certificate generation report
    @Query(value = """
        SELECT 
            EXTRACT(YEAR FROM created_at) as year,
            EXTRACT(MONTH FROM created_at) as month,
            status,
            COUNT(*) as count
        FROM certificates 
        WHERE created_at >= CURRENT_DATE - INTERVAL '12 months'
        GROUP BY EXTRACT(YEAR FROM created_at), EXTRACT(MONTH FROM created_at), status
        ORDER BY year DESC, month DESC, status
        """, nativeQuery = true)
    List<Map<String, Object>> getMonthlyCertificateReport();
}
