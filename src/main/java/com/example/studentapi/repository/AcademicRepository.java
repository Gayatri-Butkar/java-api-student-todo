package com.example.studentapi.repository;

import com.example.studentapi.model.AcademicSummary;
import com.example.studentapi.model.AttendanceRecord;
import com.example.studentapi.model.SubjectMark;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/** SQL operations for marks, attendance and academic dashboard totals. */
@Repository
public class AcademicRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<SubjectMark> markMapper = (rs, rowNum) -> new SubjectMark(
            rs.getLong("id"), rs.getLong("student_id"), rs.getString("student_name"),
            rs.getString("subject"), rs.getBigDecimal("max_marks"),
            rs.getBigDecimal("marks_obtained"), rs.getBigDecimal("percentage"),
            rs.getString("grade"));

    private final RowMapper<AttendanceRecord> attendanceMapper = (rs, rowNum) ->
            new AttendanceRecord(rs.getLong("id"), rs.getLong("student_id"),
                    rs.getString("student_name"), rs.getDate("attendance_date").toLocalDate(),
                    rs.getString("status"));

    public AcademicRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean studentExists(Long studentId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM students WHERE id = ?", Integer.class, studentId);
        return count != null && count > 0;
    }

    public boolean markExists(Long studentId, String subject) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM subject_marks WHERE student_id = ? AND LOWER(subject) = LOWER(?)",
                Integer.class, studentId, subject);
        return count != null && count > 0;
    }

    public SubjectMark saveMark(SubjectMark mark) {
        String sql = "INSERT INTO subject_marks (student_id, subject, max_marks, marks_obtained, percentage, grade) VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, mark.getStudentId(), mark.getSubject(), mark.getMaxMarks(),
                mark.getMarksObtained(), mark.getPercentage(), mark.getGrade());
        return jdbcTemplate.queryForObject(
                "SELECT sm.id, sm.student_id, s.name AS student_name, sm.subject, sm.max_marks, sm.marks_obtained, sm.percentage, sm.grade " +
                "FROM subject_marks sm JOIN students s ON s.id = sm.student_id WHERE sm.student_id = ? AND sm.subject = ?",
                markMapper, mark.getStudentId(), mark.getSubject());
    }

    public List<SubjectMark> findAllMarks() {
        return jdbcTemplate.query("SELECT sm.id, sm.student_id, s.name AS student_name, sm.subject, sm.max_marks, sm.marks_obtained, sm.percentage, sm.grade FROM subject_marks sm JOIN students s ON s.id = sm.student_id ORDER BY s.name, sm.subject", markMapper);
    }

    public List<SubjectMark> findMarksByStudent(Long studentId) {
        return jdbcTemplate.query("SELECT sm.id, sm.student_id, s.name AS student_name, sm.subject, sm.max_marks, sm.marks_obtained, sm.percentage, sm.grade FROM subject_marks sm JOIN students s ON s.id = sm.student_id WHERE sm.student_id = ? ORDER BY sm.subject", markMapper, studentId);
    }

    public boolean attendanceExists(Long studentId, java.time.LocalDate date) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM attendance_records WHERE student_id = ? AND attendance_date = ?",
                Integer.class, studentId, date);
        return count != null && count > 0;
    }

    public AttendanceRecord saveAttendance(AttendanceRecord record) {
        jdbcTemplate.update("INSERT INTO attendance_records (student_id, attendance_date, status) VALUES (?, ?, ?)",
                record.getStudentId(), record.getAttendanceDate(), record.getStatus());
        return jdbcTemplate.queryForObject(
                "SELECT a.id, a.student_id, s.name AS student_name, a.attendance_date, a.status " +
                "FROM attendance_records a JOIN students s ON s.id = a.student_id WHERE a.student_id = ? AND a.attendance_date = ?",
                attendanceMapper, record.getStudentId(), record.getAttendanceDate());
    }

    public List<AttendanceRecord> findAllAttendance() {
        return jdbcTemplate.query("SELECT a.id, a.student_id, s.name AS student_name, a.attendance_date, a.status FROM attendance_records a JOIN students s ON s.id = a.student_id ORDER BY a.attendance_date DESC, s.name", attendanceMapper);
    }

    public AcademicSummary getSummary() {
        Long students = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM students", Long.class);
        Long marks = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM subject_marks", Long.class);
        BigDecimal average = jdbcTemplate.queryForObject(
                "SELECT COALESCE(ROUND(AVG(percentage), 2), 0) FROM subject_marks", BigDecimal.class);
        Long attendance = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM attendance_records", Long.class);
        BigDecimal attendanceRate = jdbcTemplate.queryForObject(
                "SELECT COALESCE(ROUND(100.0 * SUM(CASE WHEN status IN ('PRESENT', 'LATE') THEN 1 ELSE 0 END) / NULLIF(COUNT(*), 0), 2), 0) FROM attendance_records",
                BigDecimal.class);
        return new AcademicSummary(value(students), value(marks), zero(average),
                value(attendance), zero(attendanceRate));
    }

    private long value(Long value) { return value == null ? 0 : value; }
    private BigDecimal zero(BigDecimal value) { return value == null ? BigDecimal.ZERO : value; }
}
