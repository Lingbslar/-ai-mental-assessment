package com.mental.controller;

import com.mental.common.Result;
import com.mental.config.LoginInterceptor;
import com.mental.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/music")
@RequiredArgsConstructor
public class MusicController {

    private final AiService aiService;

    @PostMapping
    public Result<?> recommend(@RequestBody Map<String, Object> body) {
        String mood = (String) body.getOrDefault("mood", "平静");
        String sentiment = (String) body.getOrDefault("sentiment", "neutral");
        int count = ((Number) body.getOrDefault("count", 8)).intValue();
        return Result.ok(aiService.recommendMusic(mood, sentiment, count));
    }
}
