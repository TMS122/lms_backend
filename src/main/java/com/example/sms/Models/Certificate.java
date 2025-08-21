package com.example.sms.Models;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "certificates")
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "certificate_id")
    private Integer certificateId;

    @OneToOne
    @JoinColumn(name = "student_id", nullable = false, unique = true)
    private Student student;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "Pending";

    @Column(name = "created_at")
    private LocalDate createdAt;

    // Constructors
    public Certificate() {
        this.createdAt = LocalDate.now();
        this.status = "Pending";
    }

    public Certificate(Student student) {
        this.student = student;
        this.status = "Pending";
        this.createdAt = LocalDate.now();
    }

    public Certificate(Student student, String status) {
        this.student = student;
        this.status = status;
        this.createdAt = LocalDate.now();
    }

    public Certificate(Integer certificateId, Student student, String status, LocalDate createdAt) {
        this.certificateId = certificateId;
        this.student = student;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Integer getCertificateId() {
        return certificateId;
    }

    public void setCertificateId(Integer certificateId) {
        this.certificateId = certificateId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        // Validate status according to database constraint
        if (status != null && (status.equals("Pending") || status.equals("Cancelled") || status.equals("Generated"))) {
            this.status = status;
        } else {
            throw new IllegalArgumentException("Invalid status. Must be 'Pending', 'Cancelled', or 'Generated'");
        }
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    // Helper methods
    public boolean isPending() {
        return "Pending".equals(this.status);
    }

    public boolean isCancelled() {
        return "Cancelled".equals(this.status);
    }

    public boolean isGenerated() {
        return "Generated".equals(this.status);
    }

    // toString
    @Override
    public String toString() {
        return "Certificate{" +
                "certificateId=" + certificateId +
                ", studentId=" + (student != null ? student.getStudentId() : null) +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
