package com.jeff.ticketing.common.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonValue;

public interface BaseEnum extends IEnum<Integer> {

    int getCode();

    String getDescription();

    @Override
    @JsonValue
    default Integer getValue() {
        return getCode();
    }

    static <E extends Enum<E> & BaseEnum> E fromCode(Class<E> enumClass, Integer code) {
        if (code == null) {
            return null;
        }
        for (E e : enumClass.getEnumConstants()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException(
                "No enum constant in " + enumClass.getSimpleName() + " with code " + code);
    }
}
