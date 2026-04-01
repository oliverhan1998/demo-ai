package com.sdcp.common.result;

import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "参数错误"),
    UNAUTHORIZED(401, "未认证"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    USER_NOT_FOUND(1001, "用户不存在"),
    PASSWORD_ERROR(1002, "密码错误"),
    USER_DISABLED(1003, "用户已被禁用"),
    USERNAME_EXISTS(1004, "用户名已存在"),
    PRODUCT_NOT_FOUND(1005, "产品不存在"),
    INVENTORY_SHORTAGE(1006, "库存不足"),
    FILE_UPLOAD_FAILED(1007, "文件上传失败"),
    FILE_NOT_FOUND(1008, "文件不存在"),
    TOKEN_EXPIRED(1009, "Token已过期"),
    TOKEN_INVALID(1010, "Token无效");

    private final int code;
    private final String message;
}
