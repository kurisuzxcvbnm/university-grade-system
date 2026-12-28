package com.example.gradesystem.controller;

import com.example.gradesystem.common.Result;
import com.example.gradesystem.dto.Requests;
import com.example.gradesystem.entity.GradeAppeal;
import com.example.gradesystem.service.AppealService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appeals")
public class AppealController {
    private final AppealService appealService;

    public AppealController(AppealService appealService) {
        this.appealService = appealService;
    }

    @GetMapping
    public Result<List<Map<String, Object>>> list(@RequestParam(required = false) String status) {
        return Result.ok(appealService.list(status));
    }

    @PostMapping
    public Result<GradeAppeal> create(@RequestBody Requests.AppealCreateRequest req) {
        return Result.ok(appealService.create(req));
    }

    @PutMapping("/{id}/handle")
    public Result<GradeAppeal> handle(@PathVariable Long id, @RequestBody Requests.AppealHandleRequest req) {
        return Result.ok(appealService.handle(id, req));
    }
}
