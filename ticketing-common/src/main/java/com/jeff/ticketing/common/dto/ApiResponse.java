package com.jeff.ticketing.common.dto;

import com.jeff.ticketing.common.filter.TraceContext;
import lombok.Data;

import java.io.Serializable;

@Data
public class ApiResponse<T> implements Serializable {

    private int code;
    private String message;
    private T data;
    private String traceId;

    private ApiResponse(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.traceId = TraceContext.getTraceId();
    }

    public static <T> ApiResponse<T> success() {
        return success(null);
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(BaseResultCode.SUCCESS.getCode(), BaseResultCode.SUCCESS.getMessage(), data);
    }

    public static <T> ApiResponse<T> failure(String message) {
        return new ApiResponse<>(BaseResultCode.FAILURE.getCode(), message, null);
    }

    public static <T> ApiResponse<T> failure(ResultCode resultCode) {
        return new ApiResponse<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    public static <T> ApiResponse<T> failure(ResultCode resultCode, String message) {
        return new ApiResponse<>(resultCode.getCode(), message, null);
    }

    public static <T> ApiResponse<T> failure(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }

    public static <T> ApiResponse<T> error() {
        return new ApiResponse<>(BaseResultCode.INTERNAL_ERROR.getCode(), BaseResultCode.INTERNAL_ERROR.getMessage(), null);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(BaseResultCode.INTERNAL_ERROR.getCode(), message, null);
    }

    public static <T> ApiResponse<T> error(ResultCode resultCode) {
        return new ApiResponse<>(resultCode.getCode(), resultCode.getMessage(), null);
    }
}
