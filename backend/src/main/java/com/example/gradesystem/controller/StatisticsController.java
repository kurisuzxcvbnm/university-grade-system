package com.example.gradesystem.controller;

import com.example.gradesystem.common.Result;
import com.example.gradesystem.service.StatisticsService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(statisticsService.overview());
    }

    @GetMapping("/teacher/{teachingClassId}")
    public Result<Map<String, Object>> teacherAnalysis(@PathVariable Long teachingClassId) {
        return Result.ok(statisticsService.teacherAnalysis(teachingClassId));
    }

    @GetMapping("/transcript")
    public Result<Map<String, Object>> transcript(@RequestParam(required = false) Long studentId) {
        return Result.ok(statisticsService.studentTranscript(studentId));
    }
}
