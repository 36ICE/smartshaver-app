package org.lanjing.shaveriot.smartshaver.util;

import lombok.Data;

/**
 * 统一响应封装。
 * <pre>
 * { "code": "200", "message": "success", "data": {} }
 * </pre>
 */
@Data
public class ApiResponse<T> {

    private String code;
    private String message;
    private T data;

    private ApiResponse(String code, String message, Object o) {
        this.code = code;
        this.message = message;
        this.data = (T) o;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>("200", "success", data);
    }

    public static <T> ApiResponse<T> fail(String code, String message) {
        return new ApiResponse<>(code, message, null);
    }

    public static <T> ApiResponse<T> fail(ErrorInfo errorInfo) {
        return new ApiResponse<>(errorInfo.getCode(), errorInfo.getMessage(), null);
    }
}
