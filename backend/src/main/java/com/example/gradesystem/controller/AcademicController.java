package com.example.gradesystem.controller;

import com.example.gradesystem.common.Result;
import com.example.gradesystem.dto.Requests;
import com.example.gradesystem.service.AcademicService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AcademicController {
    private final AcademicService academicService;

    public AcademicController(AcademicService academicService) {
        this.academicService = academicService;
    }

    @GetMapping("/academic/{resource}")
    public Result<Object> list(@PathVariable String resource, @RequestParam Map<String, Object> params) {
        return Result.ok(academicService.list(resource, params));
    }

    @PostMapping("/academic/{resource}")
    public Result<Object> create(@PathVariable String resource, @RequestBody Map<String, Object> body) {
        return Result.ok(academicService.save(resource, body));
    }

    @PutMapping("/academic/{resource}")
    public Result<Object> update(@PathVariable String resource, @RequestBody Map<String, Object> body) {
        return Result.ok(academicService.save(resource, body));
    }

    @DeleteMapping("/academic/{resource}/{id}")
    public Result<Integer> delete(@PathVariable String resource, @PathVariable Long id) {
        return Result.ok(academicService.remove(resource, id));
    }

    @GetMapping("/enrollments")
    public Result<Map<String, Object>> enrollments(@RequestParam(required = false) Long teachingClassId,
                                                   @RequestParam(required = false) Long studentId,
                                                   @RequestParam(required = false) Long semesterId,
                                                   @RequestParam(required = false) String status,
                                                   @RequestParam(required = false) String keyword,
                                                   @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "20") int size) {
        return Result.ok(academicService.enrollments(teachingClassId, studentId, semesterId, status, keyword, page, size));
    }

    @PostMapping("/enrollments")
    public Result<Map<String, Object>> enroll(@RequestBody Requests.EnrollmentCreateRequest req) {
        return Result.ok(academicService.enroll(req));
    }

    @DeleteMapping("/enrollments/{id}")
    public Result<Integer> removeEnrollment(@PathVariable Long id) {
        return Result.ok(academicService.removeEnrollment(id));
    }
}
