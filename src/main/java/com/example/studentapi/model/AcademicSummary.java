package com.example.studentapi.model;

import java.math.BigDecimal;

/** Aggregate figures displayed on the academic dashboard. */
public class AcademicSummary {
    private long totalStudents;
    private long marksEntries;
    private BigDecimal averagePercentage;
    private long attendanceEntries;
    private BigDecimal attendancePercentage;

    public AcademicSummary(long totalStudents, long marksEntries, BigDecimal averagePercentage,
                           long attendanceEntries, BigDecimal attendancePercentage) {
        this.totalStudents = totalStudents;
        this.marksEntries = marksEntries;
        this.averagePercentage = averagePercentage;
        this.attendanceEntries = attendanceEntries;
        this.attendancePercentage = attendancePercentage;
    }

    public long getTotalStudents() { return totalStudents; }
    public long getMarksEntries() { return marksEntries; }
    public BigDecimal getAveragePercentage() { return averagePercentage; }
    public long getAttendanceEntries() { return attendanceEntries; }
    public BigDecimal getAttendancePercentage() { return attendancePercentage; }
}
