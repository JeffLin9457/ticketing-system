package com.jeff.ticketing.user.controller.api;

import com.jeff.ticketing.common.dto.ApiResponse;
import com.jeff.ticketing.user.dto.*;
import com.jeff.ticketing.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserApiController {

    private final UserService userService;

    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        userService.register(request);
        return ApiResponse.success();
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(userService.login(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserInfoResponse> getUserById(@PathVariable Long id) {
        return ApiResponse.success(userService.getUserInfo(id));
    }
}
