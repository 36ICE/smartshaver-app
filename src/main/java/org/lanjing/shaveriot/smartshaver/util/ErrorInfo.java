package org.lanjing.shaveriot.smartshaver.util;

import java.text.MessageFormat;

/**
 * 错误码枚举（按模块划分）。完整列表见 device-api.md 错误码表。
 */
public enum ErrorInfo {

    // ========== 通用错误（1000-1999） ==========
    COMMON_PARAM_INVALID("1000", "参数错误"),
    COMMON_FILE_TYPE_NOT_SUPPORT("1001", "文件格式不支持"),
    COMMON_FILE_TOO_LARGE("1002", "文件超过大小限制"),
    COMMON_WX_LOGIN_FAIL("1003", "微信登录失败"),

    // ========== 用户认证（2000-2999） ==========
    AUTH_TOKEN_INVALID("2000", "未登录或Token无效"),
    AUTH_TOKEN_EXPIRED("2001", "Token已过期"),

    // ========== 设备业务（3000-3199） ==========
    BIZ_DEVICE_BIND_BY_OTHER("3001", "设备已被他人绑定"),
    BIZ_DEVICE_BIND_FAIL("3002", "设备绑定失败"),
    BIZ_DEVICE_NOT_BOUND("3003", "设备未绑定"),
    BIZ_DEVICE_NOT_BELONG("3004", "设备不属于当前用户"),
    BIZ_DEVICE_NOT_EXISTS("3005", "设备不存在"),
    BIZ_DEVICE_NAME_EMPTY("3006", "设备名称不能为空"),
    BIZ_DEVICE_BIND_LIMIT("3007", "最多只能绑定6台设备"),

    // ========== 录音业务（3100-3199） ==========
    BIZ_RECORD_UPLOAD_FAIL("3101", "录音上传失败"),
    BIZ_RECORD_NOT_EXISTS("3102", "录音不存在"),

    // ========== 素材业务（3200-3299） ==========
    BIZ_ASSET_LIMIT("3201", "每个类型最多4个素材"),
    BIZ_ASSET_NOT_EXISTS("3202", "素材不存在"),
    BIZ_ASSET_TYPE_INVALID("3203", "素材类型不合法"),
    BIZ_ASSET_UPLOAD_FAIL("3204", "素材上传失败"),

    // ========== 系统错误（5000-5999） ==========
    SYS_INTERNAL_ERROR("5000", "系统未知异常"),
    SYS_DATABASE_ERROR("5001", "数据库操作失败");

    private final String code;
    private final String message;

    ErrorInfo(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    /**
     * 生成带动态参数的错误消息（支持 {0} 占位符）。
     */
    public String formatMessage(Object... params) {
        return MessageFormat.format(message, params);
    }
}
