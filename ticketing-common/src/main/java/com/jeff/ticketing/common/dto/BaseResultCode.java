package com.jeff.ticketing.common.dto;

public enum BaseResultCode implements ResultCode {

    SUCCESS(200, "操作成功"),
    FAILURE(400, "操作失敗"),
    UNAUTHORIZED(401, "未授權"),
    FORBIDDEN(403, "禁止訪問"),
    NOT_FOUND(404, "資源不存在"),
    INTERNAL_ERROR(500, "系統內部錯誤");

    private final int code;
    private final String message;

    BaseResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
