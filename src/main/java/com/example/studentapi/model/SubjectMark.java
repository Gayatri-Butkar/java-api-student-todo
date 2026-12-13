package com.example.studentapi.model;

import java.math.BigDecimal;

/** A student's result for one subject. */
public class SubjectMark {
    private Long id;
    private Long studentId;
    private String studentName;
    private String subject;
    private BigDecimal maxMarks;
    private BigDecimal marksObtained;
    private BigDecimal percentage;
    private String grade;

    public SubjectMark() {}

    public SubjectMark(Long id, Long studentId, String studentName, String subject,
                       BigDecimal maxMarks, BigDecimal marksObtained,
                       BigDecimal percentage, String grade) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.subject = subject;
        this.maxMarks = maxMarks;
        this.marksObtained = marksObtained;
        this.percentage = percentage;
        this.grade = grade;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public BigDecimal getMaxMarks() { return maxMarks; }
    public void setMaxMarks(BigDecimal maxMarks) { this.maxMarks = maxMarks; }
    public BigDecimal getMarksObtained() { return marksObtained; }
    public void setMarksObtained(BigDecimal marksObtained) { this.marksObtained = marksObtained; }
    public BigDecimal getPercentage() { return percentage; }
    public void setPercentage(BigDecimal percentage) { this.percentage = percentage; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
}
