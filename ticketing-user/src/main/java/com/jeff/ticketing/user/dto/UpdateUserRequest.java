package com.jeff.ticketing.user.dto;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UpdateUserRequest {

    private String nickname;

    @Email(message = "email格式不正確")
    private String email;

    private String phone;
}
