package com.jeff.ticketing.common.exception;

import com.jeff.ticketing.common.dto.BaseResultCode;
import com.jeff.ticketing.common.dto.ResultCode;

public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public BusinessException(String message) {
        super(message);
        this.code = BaseResultCode.FAILURE.getCode();
    }

    public int getCode() {
        return code;
    }
}
