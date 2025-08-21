package com.example.sms.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class StudentAttendanceRequest {
    @NotNull
    private Integer attendanceId;

    @NotNull
    private Integer studentId;

    @NotBlank
    private String status;

    private String notes;

    public @NotNull Integer getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(@NotNull Integer attendanceId) {
        this.attendanceId = attendanceId;
    }

    public @NotNull Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(@NotNull Integer studentId) {
        this.studentId = studentId;
    }

    public @NotBlank String getStatus() {
        return status;
    }

    public void setStatus(@NotBlank String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
