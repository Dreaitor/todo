package com.zhang.server.controller;

import com.zhang.server.dto.response.ApiResponse;
import com.zhang.server.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/captcha")
@RequiredArgsConstructor
public class CaptchaController {

    private final AuthService authService;

    @GetMapping
    public ApiResponse<Map<String, String>> getCaptcha() {
        return ApiResponse.success(authService.generateCaptcha());
    }
}
