package org.lanjing.shaveriot.smartshaver.util;

/**
 * 业务异常。被 {@code GlobalExceptionHandler} 捕获后转为统一响应。
 */
public class BusinessException extends RuntimeException {

    private final String code;
    private final String message;

    public BusinessException(ErrorInfo errorInfo, Object... params) {
        super();
        this.code = errorInfo.getCode();
        this.message = errorInfo.formatMessage(params);
    }

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
