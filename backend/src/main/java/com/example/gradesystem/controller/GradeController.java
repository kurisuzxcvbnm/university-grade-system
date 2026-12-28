package com.example.gradesystem.controller;

import com.example.gradesystem.common.Result;
import com.example.gradesystem.dto.Requests;
import com.example.gradesystem.entity.Grade;
import com.example.gradesystem.service.GradeService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/grades")
public class GradeController {
    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    @GetMapping
    public Result<Map<String, Object>> search(
            @RequestParam(required = false) Long semesterId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long teachingClassId,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long majorId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String passStatus,
            @RequestParam(required = false) Double minScore,
            @RequestParam(required = false) Double maxScore,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.ok(gradeService.search(semesterId, courseId, teachingClassId, classId, majorId,
                departmentId, studentId, teacherId, status, passStatus, minScore, maxScore, keyword, page, size));
    }

    @PostMapping
    public Result<Grade> save(@RequestBody Requests.GradeSaveRequest req) {
        return Result.ok(gradeService.save(req));
    }

    @PostMapping("/batch")
    public Result<Integer> batchSave(@RequestBody Requests.GradeBatchSaveRequest req) {
        return Result.ok(gradeService.batchSave(req));
    }

    @PostMapping("/submit")
    public Result<Integer> submit(@RequestBody Requests.GradeSubmitRequest req) {
        return Result.ok(gradeService.submit(req));
    }

    @PostMapping("/review")
    public Result<Integer> review(@RequestBody Requests.GradeReviewRequest req) {
        return Result.ok(gradeService.review(req));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) Long semesterId,
                                         @RequestParam(required = false) Long courseId,
                                         @RequestParam(required = false) Long teachingClassId,
                                         @RequestParam(required = false) Long classId,
                                         @RequestParam(required = false) Long studentId,
                                         @RequestParam(required = false) String status,
                                         @RequestParam(required = false) String keyword) {
        byte[] csv = gradeService.exportCsv(semesterId, courseId, teachingClassId, classId, studentId, status, keyword);
        String filename = URLEncoder.encode("成绩导出.csv", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(csv);
    }
}
