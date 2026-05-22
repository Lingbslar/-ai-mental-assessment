package com.mental.controller;

import com.mental.common.Result;
import com.mental.config.LoginInterceptor;
import com.mental.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/meditate")
@RequiredArgsConstructor
public class MeditationController {

    private final AiService aiService;

    @PostMapping
    public Result<?> generate(@RequestBody Map<String, Object> body) {
        String mood = (String) body.getOrDefault("mood", "平静");
        int duration = ((Number) body.getOrDefault("duration", 5)).intValue();
        return Result.ok(aiService.generateMeditation(mood, duration));
    }
}
