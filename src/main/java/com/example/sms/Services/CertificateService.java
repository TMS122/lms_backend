package com.example.sms.Services;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.sms.Models.Certificate;
import com.example.sms.Models.Student;
import com.example.sms.Repositories.CertificateRepository;
import com.example.sms.Repositories.StudentRepository;

@Service
public class CertificateService {
    
    @Autowired
    private CertificateRepository certificateRepository;
    
    @Autowired
    private StudentRepository studentRepository;

    // Get all certificates
    public List<Certificate> getAllCertificates() {
        return certificateRepository.findAll();
    }
    
    // Get certificate by ID
    public Certificate getCertificateById(Integer id) {
        return certificateRepository.findById(id)
            .orElse(null);
    }
    
    // Get certificate by student ID
    public Certificate getCertificateByStudentId(Integer studentId) {
        return certificateRepository.findByStudentStudentId(studentId)
            .orElse(null);
    }
    
    // Get certificates by status
    public List<Certificate> getCertificatesByStatus(String status) {
        return certificateRepository.findByStatusOrderByCreatedAtDesc(status);
    }
    
    // Create new certificate
    public Certificate createCertificate(Certificate certificate) {
        // Validate student exists
        if (certificate.getStudent() == null || certificate.getStudent().getStudentId() == null) {
            throw new RuntimeException("Student is required for certificate creation");
        }
        
        // Check if student exists
        Optional<Student> student = studentRepository.findById(certificate.getStudent().getStudentId());
        if (student.isEmpty()) {
            throw new RuntimeException("Student not found with id: " + certificate.getStudent().getStudentId());
        }
        
        // Check if certificate already exists for this student
        if (certificateRepository.existsByStudentStudentId(certificate.getStudent().getStudentId())) {
            throw new RuntimeException("Certificate already exists for student with id: " + certificate.getStudent().getStudentId());
        }
        
        // Set the student object
        certificate.setStudent(student.get());
        
        return certificateRepository.save(certificate);
    }
    
    // Update certificate
    public Certificate updateCertificate(Integer id, Certificate certificate) {
        return certificateRepository.findById(id)
            .map(existing -> {
                // Update status if provided
                if (certificate.getStatus() != null) {
                    existing.setStatus(certificate.getStatus());
                }
                
                // Update student if provided
                if (certificate.getStudent() != null && certificate.getStudent().getStudentId() != null) {
                    Optional<Student> student = studentRepository.findById(certificate.getStudent().getStudentId());
                    if (student.isPresent()) {
                        existing.setStudent(student.get());
                    }
                }
                
                // Update created date if provided
                if (certificate.getCreatedAt() != null) {
                    existing.setCreatedAt(certificate.getCreatedAt());
                }
                
                return certificateRepository.save(existing);
            })
            .orElseThrow(() -> new RuntimeException("Certificate not found with id: " + id));
    }
    
    // Delete certificate
    public void deleteCertificate(Integer id) {
        if (!certificateRepository.existsById(id)) {
            throw new RuntimeException("Certificate not found with id: " + id);
        }
        certificateRepository.deleteById(id);
    }
    
    // Generate certificate (change status to Generated)
    public Certificate generateCertificate(Integer id) {
        return certificateRepository.findById(id)
            .map(certificate -> {
                certificate.setStatus("Generated");
                return certificateRepository.save(certificate);
            })
            .orElseThrow(() -> new RuntimeException("Certificate not found with id: " + id));
    }
    
    // Cancel certificate (change status to Cancelled)
    public Certificate cancelCertificate(Integer id) {
        return certificateRepository.findById(id)
            .map(certificate -> {
                certificate.setStatus("Cancelled");
                return certificateRepository.save(certificate);
            })
            .orElseThrow(() -> new RuntimeException("Certificate not found with id: " + id));
    }
    
    // Reactivate certificate (change status back to Pending)
    public Certificate reactivateCertificate(Integer id) {
        return certificateRepository.findById(id)
            .map(certificate -> {
                certificate.setStatus("Pending");
                return certificateRepository.save(certificate);
            })
            .orElseThrow(() -> new RuntimeException("Certificate not found with id: " + id));
    }
    
    // Get certificate statistics
    public List<Map<String, Object>> getCertificateStatistics() {
        return certificateRepository.getCertificateStatistics();
    }
    
    // Get certificates with student details
    public List<Map<String, Object>> getCertificatesWithStudentDetails() {
        return certificateRepository.getCertificatesWithStudentDetails();
    }
    
    // Get certificates by grade
    public List<Map<String, Object>> getCertificatesByGrade(Integer gradeId) {
        return certificateRepository.getCertificatesByGrade(gradeId);
    }
    
    // Get pending certificates count
    public Integer getPendingCertificatesCount() {
        return certificateRepository.getPendingCertificatesCount();
    }
    
    // Get certificates by date range
    public List<Map<String, Object>> getCertificatesByDateRange(String startDate, String endDate) {
        return certificateRepository.getCertificatesByDateRange(startDate, endDate);
    }
    
    // Get monthly certificate report
    public List<Map<String, Object>> getMonthlyCertificateReport() {
        return certificateRepository.getMonthlyCertificateReport();
    }
    
    // Bulk operations
    public List<Certificate> createCertificatesForStudents(List<Integer> studentIds) {
        return studentIds.stream()
            .filter(studentId -> !certificateRepository.existsByStudentStudentId(studentId))
            .map(studentId -> {
                Optional<Student> student = studentRepository.findById(studentId);
                if (student.isPresent()) {
                    Certificate certificate = new Certificate(student.get());
                    return certificateRepository.save(certificate);
                }
                return null;
            })
            .filter(certificate -> certificate != null)
            .toList();
    }
    
    // Bulk status update
    public List<Certificate> updateCertificatesStatus(List<Integer> certificateIds, String status) {
        return certificateIds.stream()
            .map(id -> {
                Optional<Certificate> certificate = certificateRepository.findById(id);
                if (certificate.isPresent()) {
                    certificate.get().setStatus(status);
                    return certificateRepository.save(certificate.get());
                }
                return null;
            })
            .filter(certificate -> certificate != null)
            .toList();
    }
}
