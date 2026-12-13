package com.example.studentapi.model;

import java.time.LocalDate;

/** One attendance entry for a student on a particular date. */
public class AttendanceRecord {
    private Long id;
    private Long studentId;
    private String studentName;
    private LocalDate attendanceDate;
    private String status;

    public AttendanceRecord() {}

    public AttendanceRecord(Long id, Long studentId, String studentName,
                            LocalDate attendanceDate, String status) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.attendanceDate = attendanceDate;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public LocalDate getAttendanceDate() { return attendanceDate; }
    public void setAttendanceDate(LocalDate attendanceDate) { this.attendanceDate = attendanceDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
