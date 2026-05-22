package com.mental.controller;

import com.mental.common.Result;
import com.mental.config.LoginInterceptor;
import com.mental.dto.DiaryDTO;
import com.mental.service.DiaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/diary")
@RequiredArgsConstructor
public class DiaryController {

    private final DiaryService diaryService;

    @PostMapping
    public Result<?> create(@RequestBody DiaryDTO dto) {
        Long userId = LoginInterceptor.USER_ID.get();
        return Result.ok(diaryService.createDiary(userId, dto));
    }

    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "20") Integer size,
                          @RequestParam(required = false) String sentiment) {
        Long userId = LoginInterceptor.USER_ID.get();
        return Result.ok(diaryService.getDiaryList(userId, page, size, sentiment));
    }

    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        return Result.ok(diaryService.getDiaryDetail(id));
    }
}
