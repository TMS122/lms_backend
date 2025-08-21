package com.example.sms.Models;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "materials")
public class Materials {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "material_id")
    private Integer materialId;

    @Column(name = "title")
    private String title;

    @Column(name = "description")
    private String description;

    @Column(name = "material")
    private byte[] material;

    @Column(name = "material_file")
    private String materialFile;

    @Column(name = "grade_subject_id")
    private Integer gradeSubjectId;

    @ManyToOne
    @JoinColumn(name = "grade_subject_id", insertable = false, updatable = false)
    private GradeSubject gradeSubject;
    @Transient // This annotation prevents the field from being persisted
    private String base64Content;

    // Add getter and setter
    public String getBase64Content() {
        return base64Content;
    }

    public void setBase64Content(String base64Content) {
        this.base64Content = base64Content;
    }
    // Getters and Setters
    public Integer getMaterialId() {
        return materialId;
    }

    public void setMaterialId(Integer materialId) {
        this.materialId = materialId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public byte[] getMaterial() {
        return material;
    }

    public void setMaterial(byte[] material) {
        this.material = material;
    }

    public String getMaterialFile() {
        return materialFile;
    }

    public void setMaterialFile(String materialFile) {
        this.materialFile = materialFile;
    }

    public Integer getGradeSubjectId() {
        return gradeSubjectId;
    }

    public void setGradeSubjectId(Integer gradeSubjectId) {
        this.gradeSubjectId = gradeSubjectId;
    }

    public GradeSubject getGradeSubject() {
        return gradeSubject;
    }

    public void setGradeSubject(GradeSubject gradeSubject) {
        this.gradeSubject = gradeSubject;
    }
}