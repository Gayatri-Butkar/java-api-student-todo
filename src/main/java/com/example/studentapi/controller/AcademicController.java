package com.example.studentapi.controller;

import com.example.studentapi.model.AcademicSummary;
import com.example.studentapi.model.AttendanceRecord;
import com.example.studentapi.model.SubjectMark;
import com.example.studentapi.service.AcademicService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** REST endpoints for subject marks, attendance and dashboard statistics. */
@RestController
@RequestMapping("/api/academics")
public class AcademicController {
    private final AcademicService academicService;

    public AcademicController(AcademicService academicService) {
        this.academicService = academicService;
    }

    @GetMapping("/summary")
    public ResponseEntity<AcademicSummary> getSummary() {
        return ResponseEntity.ok(academicService.getSummary());
    }

    @GetMapping("/marks")
    public ResponseEntity<List<SubjectMark>> getAllMarks() {
        return ResponseEntity.ok(academicService.getAllMarks());
    }

    @GetMapping("/students/{studentId}/marks")
    public ResponseEntity<List<SubjectMark>> getStudentMarks(@PathVariable Long studentId) {
        return ResponseEntity.ok(academicService.getMarks(studentId));
    }

    @PostMapping("/marks")
    public ResponseEntity<SubjectMark> addMark(@RequestBody SubjectMark mark) {
        return ResponseEntity.status(HttpStatus.CREATED).body(academicService.addMark(mark));
    }

    @GetMapping("/attendance")
    public ResponseEntity<List<AttendanceRecord>> getAttendance() {
        return ResponseEntity.ok(academicService.getAllAttendance());
    }

    @PostMapping("/attendance")
    public ResponseEntity<AttendanceRecord> addAttendance(@RequestBody AttendanceRecord record) {
        return ResponseEntity.status(HttpStatus.CREATED).body(academicService.addAttendance(record));
    }
}
