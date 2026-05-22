package com.mental.controller;

import com.mental.common.Result;
import com.mental.config.LoginInterceptor;
import com.mental.dto.SubmitScaleDTO;
import com.mental.service.ScaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/scale")
@RequiredArgsConstructor
public class ScaleController {

    private final ScaleService scaleService;

    @GetMapping("/list")
    public Result<?> list() {
        Long userId = LoginInterceptor.USER_ID.get();
        return Result.ok(scaleService.getScaleList(userId));
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        return Result.ok(scaleService.getScaleDetail(id));
    }

    @PostMapping("/record")
    public Result<?> submit(@RequestBody SubmitScaleDTO dto) {
        Long userId = LoginInterceptor.USER_ID.get();
        return Result.ok(scaleService.submitScale(userId, dto));
    }

    @GetMapping("/record/{id}")
    public Result<?> recordDetail(@PathVariable Long id) {
        return Result.ok(scaleService.getRecordDetail(id));
    }

    @GetMapping("/record/history/{scaleId}")
    public Result<?> history(@PathVariable Long scaleId) {
        Long userId = LoginInterceptor.USER_ID.get();
        return Result.ok(scaleService.getHistory(userId, scaleId));
    }

    @GetMapping("/record/recent")
    public Result<?> recent() {
        Long userId = LoginInterceptor.USER_ID.get();
        return Result.ok(scaleService.getRecent(userId));
    }

    @PostMapping("/interpret")
    public Result<?> interpret(@RequestBody Map<String, Object> body) {
        String scaleName = (String) body.get("scaleName");
        @SuppressWarnings("unchecked")
        Map<String, Object> scores = (Map<String, Object>) body.get("scores");
        return Result.ok(scaleService.aiInterpretDirect(scaleName, scores));
    }
}
