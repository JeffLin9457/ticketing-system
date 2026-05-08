package com.jeff.ticketing.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jeff.ticketing.common.entity.BaseEntity;
import com.jeff.ticketing.user.enums.UserStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user")
public class User extends BaseEntity {

    private String username;

    private String password;

    private String nickname;

    private String email;

    private String phone;

    private UserStatus status;
}
