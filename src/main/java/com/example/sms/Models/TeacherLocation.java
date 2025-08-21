package com.example.sms.Models;

import jakarta.persistence.*;

@Entity
@Table(name="teacher_location")
public class TeacherLocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "teacher_location_id")
    private Integer teacherLocationId;
    
    @ManyToOne
    @JoinColumn(name = "location_id", referencedColumnName = "location_id")
    private Locations location;
    
    @ManyToOne
    @JoinColumn(name = "teacher_id", referencedColumnName = "teacher_id")
    private Teacher teacher;

    // Getters and setters remain the same but should reflect the new field names
    public Integer getTeacherLocationId() {
        return teacherLocationId;
    }

    public void setTeacherLocationId(Integer teacherLocationId) {
        this.teacherLocationId = teacherLocationId;
    }

    public Locations getLocation() {
        return location;
    }

    public void setLocation(Locations location) {
        this.location = location;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }
}