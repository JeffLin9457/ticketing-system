package com.jeff.ticketing.user.service;

import com.jeff.ticketing.user.dto.*;

public interface UserService {

    void register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    void logout(Long userId);

    UserInfoResponse getUserInfo(Long userId);

    void updateUser(Long userId, UpdateUserRequest request);
}
