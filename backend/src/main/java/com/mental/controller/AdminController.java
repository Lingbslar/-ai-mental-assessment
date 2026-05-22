package com.mental.controller;

import com.mental.common.Result;
import com.mental.entity.Question;
import com.mental.entity.Scale;
import com.mental.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> body) {
        return Result.ok(adminService.login(body.get("username"), body.get("password")));
    }

    @GetMapping("/dashboard")
    public Result<?> dashboard() { return Result.ok(adminService.dashboard()); }

    @GetMapping("/users")
    public Result<?> users(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "15") int size,
                           @RequestParam(required = false) String keyword) {
        return Result.ok(adminService.userList(page, size, keyword));
    }

    @GetMapping("/users/{id}")
    public Result<?> userDetail(@PathVariable Long id) { return Result.ok(adminService.userDetail(id)); }

    @PutMapping("/users/{id}/status")
    public Result<?> toggleUser(@PathVariable Long id) { adminService.toggleUserStatus(id); return Result.ok(); }

    @GetMapping("/scales")
    public Result<?> scales() { return Result.ok(adminService.scaleList()); }

    @PutMapping("/scales/{id}")
    public Result<?> updateScale(@PathVariable Long id, @RequestBody Scale scale) {
        adminService.updateScale(id, scale); return Result.ok();
    }

    @GetMapping("/scales/{id}/questions")
    public Result<?> questions(@PathVariable Long id) { return Result.ok(adminService.questionList(id)); }

    @PostMapping("/scales/{id}/questions")
    public Result<?> addQuestion(@PathVariable Long id, @RequestBody Question question) {
        adminService.addQuestion(id, question); return Result.ok();
    }

    @PutMapping("/questions/{id}")
    public Result<?> updateQuestion(@PathVariable Long id, @RequestBody Question question) {
        adminService.updateQuestion(id, question); return Result.ok();
    }

    @DeleteMapping("/questions/{id}")
    public Result<?> deleteQuestion(@PathVariable Long id) { adminService.deleteQuestion(id); return Result.ok(); }

    @GetMapping("/alerts")
    public Result<?> alerts(@RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "15") int size,
                            @RequestParam(required = false) Integer riskLevel,
                            @RequestParam(required = false) Integer status) {
        return Result.ok(adminService.alertList(page, size, riskLevel, status));
    }

    @GetMapping("/alerts/{id}")
    public Result<?> alertDetail(@PathVariable Long id) { return Result.ok(adminService.alertDetail(id)); }

    @PutMapping("/alerts/{id}")
    public Result<?> handleAlert(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        adminService.handleAlert(id, (Integer) body.get("status"), (String) body.get("note"));
        return Result.ok();
    }

    @GetMapping("/settings")
    public Result<?> getSettings() { return Result.ok(adminService.getSettings()); }

    @PutMapping("/settings")
    public Result<?> updateSettings(@RequestBody Map<String, String> body) {
        adminService.updateSettings(body); return Result.ok();
    }
}
