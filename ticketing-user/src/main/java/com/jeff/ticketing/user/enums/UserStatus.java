package com.jeff.ticketing.user.enums;

import com.jeff.ticketing.common.enums.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserStatus implements BaseEnum {

    ACTIVE(1, "啟用"),
    DISABLED(0, "停用");

    private final int code;
    private final String description;
}
