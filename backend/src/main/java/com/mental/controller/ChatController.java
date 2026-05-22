package com.mental.controller;

import com.mental.common.Result;
import com.mental.config.LoginInterceptor;
import com.mental.dto.ChatDTO;
import com.mental.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final AiService aiService;

    @PostMapping
    public Result<?> chat(@RequestBody ChatDTO dto) {
        Long userId = LoginInterceptor.USER_ID.get();
        String reply = aiService.chat(dto.getMessage(), dto.getHistory());
        return Result.ok(reply);
    }
}
