package com.jeff.ticketing.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeff.ticketing.common.exception.BusinessException;
import com.jeff.ticketing.user.dto.*;
import com.jeff.ticketing.user.entity.User;
import com.jeff.ticketing.user.enums.UserStatus;
import com.jeff.ticketing.user.mapper.UserMapper;
import com.jeff.ticketing.user.service.UserService;
import com.jeff.ticketing.user.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();
    private static final String TOKEN_KEY_PREFIX = "user:token:";
    private static final long TOKEN_TTL_HOURS = 24;

    @Override
    public void register(RegisterRequest request) {
        // 檢查 username 唯一
        Long usernameCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (usernameCount > 0) {
            throw new BusinessException("用戶名已存在");
        }

        // 檢查 email 唯一
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            Long emailCount = userMapper.selectCount(
                    new LambdaQueryWrapper<User>().eq(User::getEmail, request.getEmail()));
            if (emailCount > 0) {
                throw new BusinessException("Email已被使用");
            }
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(PASSWORD_ENCODER.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setStatus(UserStatus.ACTIVE);
        userMapper.insert(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        log.info("test: {}",request);
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (user == null || !PASSWORD_ENCODER.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用戶名或密碼錯誤");
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException("帳號已被停用");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        redisTemplate.opsForValue().set(TOKEN_KEY_PREFIX + user.getId(), token, TOKEN_TTL_HOURS, TimeUnit.HOURS);

        return new LoginResponse(token, user.getId(), user.getUsername());
    }

    @Override
    public void logout(Long userId) {
        redisTemplate.delete(TOKEN_KEY_PREFIX + userId);
    }

    @Override
    public UserInfoResponse getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用戶不存在");
        }
        return toUserInfoResponse(user);
    }

    @Override
    public void updateUser(Long userId, UpdateUserRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用戶不存在");
        }

        // 檢查 email 唯一（排除自己）
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            Long emailCount = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getEmail, request.getEmail())
                            .ne(User::getId, userId));
            if (emailCount > 0) {
                throw new BusinessException("Email已被使用");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }

        userMapper.updateById(user);
    }

    private UserInfoResponse toUserInfoResponse(User user) {
        UserInfoResponse response = new UserInfoResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        return response;
    }
}
