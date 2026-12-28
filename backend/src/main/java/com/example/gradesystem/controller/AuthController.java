package com.example.gradesystem.controller;

import com.example.gradesystem.common.Result;
import com.example.gradesystem.dto.Requests;
import com.example.gradesystem.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        return Result.ok(Map.of("status", "UP", "service", "university-grade-system", "version", "1.0.0"));
    }

    @PostMapping("/auth/login")
    public Result<Map<String, Object>> login(@RequestBody Requests.LoginRequest req) {
        return Result.ok(authService.login(req));
    }

    @GetMapping("/auth/me")
    public Result<Map<String, Object>> me() {
        return Result.ok(authService.currentUser());
    }

    @PostMapping("/auth/change-password")
    public Result<Void> changePassword(@RequestBody Requests.ChangePasswordRequest req) {
        authService.changePassword(req);
        return Result.ok();
    }
}
