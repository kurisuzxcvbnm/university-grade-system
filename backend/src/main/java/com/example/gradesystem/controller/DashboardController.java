package com.example.gradesystem.controller;

import com.example.gradesystem.common.Result;
import com.example.gradesystem.entity.AuditLog;
import com.example.gradesystem.service.AcademicService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DashboardController {
    private final AcademicService academicService;

    public DashboardController(AcademicService academicService) {
        this.academicService = academicService;
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(academicService.dashboard());
    }

    @GetMapping("/meta")
    public Result<Map<String, Object>> meta() {
        return Result.ok(academicService.meta());
    }

    @GetMapping("/logs")
    public Result<List<AuditLog>> logs(@RequestParam(defaultValue = "50") int limit) {
        return Result.ok(academicService.logs(limit));
    }
}
