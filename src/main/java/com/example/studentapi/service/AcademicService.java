package com.example.studentapi.service;

import com.example.studentapi.model.AcademicSummary;
import com.example.studentapi.model.AttendanceRecord;
import com.example.studentapi.model.SubjectMark;
import com.example.studentapi.repository.AcademicRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/** Validates academic inputs and applies grading rules before persistence. */
@Service
public class AcademicService {
    private static final Set<String> ATTENDANCE_STATUSES = Set.of("PRESENT", "ABSENT", "LATE");
    private final AcademicRepository repository;

    public AcademicService(AcademicRepository repository) {
        this.repository = repository;
    }

    public SubjectMark addMark(SubjectMark mark) {
        if (mark == null || mark.getStudentId() == null) {
            throw new IllegalArgumentException("Select a valid student.");
        }
        if (!repository.studentExists(mark.getStudentId())) {
            throw new IllegalArgumentException("Student ID does not exist.");
        }
        if (mark.getSubject() == null || mark.getSubject().trim().isEmpty()) {
            throw new IllegalArgumentException("Subject is required.");
        }
        if (mark.getSubject().trim().length() > 100) {
            throw new IllegalArgumentException("Subject must be 100 characters or fewer.");
        }
        if (mark.getMaxMarks() == null || mark.getMarksObtained() == null
                || mark.getMaxMarks().compareTo(BigDecimal.ZERO) <= 0
                || mark.getMarksObtained().compareTo(BigDecimal.ZERO) < 0
                || mark.getMarksObtained().compareTo(mark.getMaxMarks()) > 0) {
            throw new IllegalArgumentException("Marks must be between zero and the maximum marks, and maximum marks must be positive.");
        }
        String subject = mark.getSubject().trim();
        if (repository.markExists(mark.getStudentId(), subject)) {
            throw new IllegalArgumentException("Marks for this subject are already recorded for this student.");
        }
        BigDecimal percentage = mark.getMarksObtained()
                .multiply(BigDecimal.valueOf(100))
                .divide(mark.getMaxMarks(), 2, RoundingMode.HALF_UP);
        mark.setSubject(subject);
        mark.setPercentage(percentage);
        mark.setGrade(gradeFor(percentage));
        return repository.saveMark(mark);
    }

    private String gradeFor(BigDecimal percentage) {
        if (percentage.compareTo(BigDecimal.valueOf(90)) >= 0) return "A+";
        if (percentage.compareTo(BigDecimal.valueOf(80)) >= 0) return "A";
        if (percentage.compareTo(BigDecimal.valueOf(70)) >= 0) return "B";
        if (percentage.compareTo(BigDecimal.valueOf(60)) >= 0) return "C";
        if (percentage.compareTo(BigDecimal.valueOf(50)) >= 0) return "D";
        return "F";
    }

    public List<SubjectMark> getAllMarks() { return repository.findAllMarks(); }
    public List<SubjectMark> getMarks(Long studentId) {
        if (!repository.studentExists(studentId)) throw new IllegalArgumentException("Student ID does not exist.");
        return repository.findMarksByStudent(studentId);
    }

    public AttendanceRecord addAttendance(AttendanceRecord record) {
        if (record == null || record.getStudentId() == null) throw new IllegalArgumentException("Select a valid student.");
        if (!repository.studentExists(record.getStudentId())) throw new IllegalArgumentException("Student ID does not exist.");
        if (record.getAttendanceDate() == null || record.getAttendanceDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Enter a valid attendance date (today or earlier).");
        }
        if (record.getStatus() == null) throw new IllegalArgumentException("Attendance status is required.");
        String status = record.getStatus().trim().toUpperCase();
        if (!ATTENDANCE_STATUSES.contains(status)) throw new IllegalArgumentException("Status must be PRESENT, ABSENT or LATE.");
        if (repository.attendanceExists(record.getStudentId(), record.getAttendanceDate())) {
            throw new IllegalArgumentException("Attendance is already recorded for this student on this date.");
        }
        record.setStatus(status);
        return repository.saveAttendance(record);
    }

    public List<AttendanceRecord> getAllAttendance() { return repository.findAllAttendance(); }
    public AcademicSummary getSummary() { return repository.getSummary(); }
}
