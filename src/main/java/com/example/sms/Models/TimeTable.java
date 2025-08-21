package com.example.sms.Models;

import jakarta.persistence.*;

@Entity
@Table(name = "time_table")
public class TimeTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer timeTableId;

    @ManyToOne
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass classEntity;

    @Column(name = "day_of_week", nullable = false)
    private String dayOfWeek;

    @ManyToOne
    @JoinColumn(name = "time")
    private TimeSlot timeSlot;

    @ManyToOne
    @JoinColumn(name = "location_id")
    private Locations location;

    @ManyToOne
    @JoinColumn(name = "grade_subject_id")
    private GradeSubject gradeSubject;

    @Column(name = "session_type", nullable = false)
    private String sessionType;

    public Integer getTimeTableId() {
        return timeTableId;
    }

    public void setTimeTableId(Integer timeTableId) {
        this.timeTableId = timeTableId;
    }

    public SchoolClass getClassEntity() {
        return classEntity;
    }

    public void setClassEntity(SchoolClass classEntity) {
        this.classEntity = classEntity;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(TimeSlot timeSlot) {
        this.timeSlot = timeSlot;
    }

    public Locations getLocation() {
        return location;
    }

    public void setLocation(Locations location) {
        this.location = location;
    }

    public GradeSubject getGradeSubject() {
        return gradeSubject;
    }

    public void setGradeSubject(GradeSubject gradeSubject) {
        this.gradeSubject = gradeSubject;
    }

    public String getSessionType() {
        return sessionType;
    }

    public void setSessionType(String sessionType) {
        this.sessionType = sessionType;
    }
}
