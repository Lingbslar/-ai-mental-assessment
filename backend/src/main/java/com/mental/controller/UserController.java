package com.mental.controller;

import com.mental.common.Result;
import com.mental.config.LoginInterceptor;
import com.mental.dto.*;
import com.mental.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.ok(userService.register(dto));
    }

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(userService.login(dto));
    }

    @GetMapping("/info")
    public Result<?> getInfo() {
        Long userId = LoginInterceptor.USER_ID.get();
        return Result.ok(userService.getUserInfo(userId));
    }

    @PutMapping("/info")
    public Result<?> updateInfo(@RequestBody UpdateUserDTO dto) {
        Long userId = LoginInterceptor.USER_ID.get();
        userService.updateUserInfo(userId, dto);
        return Result.ok();
    }

    @PutMapping("/password")
    public Result<?> updatePassword(@Valid @RequestBody UpdatePasswordDTO dto) {
        Long userId = LoginInterceptor.USER_ID.get();
        userService.updatePassword(userId, dto);
        return Result.ok();
    }
}
