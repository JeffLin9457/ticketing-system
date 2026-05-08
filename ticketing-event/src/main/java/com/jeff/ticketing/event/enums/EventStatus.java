package com.jeff.ticketing.event.enums;

import com.jeff.ticketing.common.enums.BaseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EventStatus implements BaseEnum {

    DRAFT(0, "草稿"),
    PUBLISHED(1, "已上架"),
    ENDED(2, "已結束"),
    CANCELLED(3, "已取消");

    private final int code;
    private final String description;
}
