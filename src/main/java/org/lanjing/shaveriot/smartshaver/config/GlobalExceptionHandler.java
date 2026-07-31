package org.lanjing.shaveriot.smartshaver.config;

import lombok.extern.slf4j.Slf4j;
import org.lanjing.shaveriot.smartshaver.util.ApiResponse;
import org.lanjing.shaveriot.smartshaver.util.BusinessException;
import org.lanjing.shaveriot.smartshaver.util.ErrorInfo;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * 全局异常处理。
 * <p>
 * 分级记录日志：
 * - 业务异常（BusinessException）：WARN 级，属预期内分支，不打堆栈
 * - 参数校验异常：WARN 级
 * - 系统未知异常：ERROR 级，打印完整堆栈，便于定位
 * <p>
 * 所有异常日志自动携带 MDC 中的 traceId（由 {@link TraceIdFilter} 注入）。
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 业务异常：预期内的业务规则不满足，仅 WARN 不打堆栈。
     */
    @ExceptionHandler(BusinessException.class)
    public ApiResponse<?> handleBusinessException(BusinessException ex) {
        log.warn("[BIZ-EX] code={} msg={}", ex.getCode(), ex.getMessage());
        return ApiResponse.fail(ex.getCode(), ex.getMessage());
    }

    /**
     * 上传文件超限。
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ApiResponse<?> handleMaxUploadSize(MaxUploadSizeExceededException ex) {
        log.warn("[BIZ-EX] 文件超过大小限制: {}", ex.getMessage());
        return ApiResponse.fail(ErrorInfo.COMMON_FILE_TOO_LARGE);
    }

    /**
     * 参数校验异常（@Valid / @RequestBody 校验失败）。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<?> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ":" + fe.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("参数错误");
        log.warn("[BIZ-EX] 参数校验失败: {}", msg);
        return ApiResponse.fail(ErrorInfo.COMMON_PARAM_INVALID.getCode(), msg);
    }

    /**
     * 兜底系统异常：未知错误，ERROR + 完整堆栈，运维重点关注的对象。
     */
    @ExceptionHandler(Exception.class)
    public ApiResponse<?> handleGlobalException(Exception ex) {
        log.error("[SYS-EX] 系统未知异常 traceId={}", org.slf4j.MDC.get(TraceIdFilter.MDC_TRACE_ID), ex);
        return ApiResponse.fail(ErrorInfo.SYS_INTERNAL_ERROR);
    }
}
