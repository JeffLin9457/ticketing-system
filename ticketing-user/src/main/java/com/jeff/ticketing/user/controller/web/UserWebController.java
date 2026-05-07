package com.jeff.ticketing.user.controller.web;


import com.jeff.ticketing.common.context.UserContext;
import com.jeff.ticketing.common.dto.ApiResponse;
import com.jeff.ticketing.common.exception.BusinessException;
import com.jeff.ticketing.user.dto.UpdateUserRequest;
import com.jeff.ticketing.user.dto.UserInfoResponse;
import com.jeff.ticketing.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/web/user")
@RequiredArgsConstructor
public class UserWebController {

    private final UserService userService;

    @GetMapping("/me")
    public ApiResponse<UserInfoResponse> me() {
        Long userId = requireUserId();
        return ApiResponse.success(userService.getUserInfo(userId));
    }

    @PutMapping("/me")
    public ApiResponse<Void> updateMe(@Valid @RequestBody UpdateUserRequest request) {
        Long userId = requireUserId();
        userService.updateUser(userId, request);
        return ApiResponse.success();
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        Long userId = requireUserId();
        userService.logout(userId);
        return ApiResponse.success();
    }

    private Long requireUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("未登入或缺少用戶身份");
        }
        return userId;
    }
}
