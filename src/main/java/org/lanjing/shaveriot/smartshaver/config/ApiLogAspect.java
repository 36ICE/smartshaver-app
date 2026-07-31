package org.lanjing.shaveriot.smartshaver.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * API 日志切面。
 * <p>
 * 自动记录所有 Controller 方法的：方法签名、入参（脱敏）、出参、耗时。
 * 配合 {@link TraceIdFilter} 写入的 traceId，可在 api.log 中串联完整请求链路。
 * <p>
 * 脱敏规则：参数名含 password/secret/token 的值统一替换为 ***。
 */
@Aspect
@Component
public class ApiLogAspect {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** 专用 logger "API"：日志进 api.log（additivity=false 不进 app.log） */
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger("API");

    /** 需要脱敏的参数名关键字（小写匹配） */
    private static final String[] SENSITIVE_KEYS = {"password", "secret", "token", "authorization"};

    /** 出参（返回值）打印的最大长度，超出截断 */
    private static final int MAX_RESP_LEN = 1000;

    /** 入参（请求体）打印的最大长度，超出截断 */
    private static final int MAX_REQ_LEN = 1000;

    /**
     * 切入所有 Controller 包下的公共方法。
     */
    @Pointcut("execution(public * org.lanjing.shaveriot.smartshaver.controller..*.*(..))")
    public void controllerPointcut() {}

    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        String method = pjp.getSignature().getDeclaringType().getSimpleName() + "." + pjp.getSignature().getName();
        String args = truncate(safeArgs(pjp.getArgs()), MAX_REQ_LEN);

        long start = System.currentTimeMillis();
        try {
            Object result = pjp.proceed();
            long cost = System.currentTimeMillis() - start;
            String resp = truncate(safeResult(result), MAX_RESP_LEN);
            log.info("[API-OUT] {} args={} resp={} ({}ms)", method, args, resp, cost);
            return result;
        } catch (Throwable e) {
            long cost = System.currentTimeMillis() - start;
            // 业务异常不在此重复打 ERROR（由 GlobalExceptionHandler 统一处理），仅记录调用失败
            log.warn("[API-ERR] {} args={} ({}ms) throw {}", method, args, cost, e.getClass().getSimpleName());
            throw e;
        }
    }

    /** 安全序列化入参：过滤不可序列化对象 + 脱敏 */
    private String safeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "{}";
        }
        List<Object> filtered = new ArrayList<>();
        for (Object arg : args) {
            if (arg == null) {
                filtered.add(null);
            } else if (arg instanceof HttpServletRequest || arg instanceof HttpServletResponse
                    || arg instanceof MultipartFile || arg.getClass().getName().contains("InputStream")) {
                // 请求/响应/文件/流对象不打印内容
                filtered.add("<" + arg.getClass().getSimpleName() + ">");
            } else {
                filtered.add(arg);
            }
        }
        try {
            String json = MAPPER.writeValueAsString(filtered.size() == 1 ? filtered.get(0) : filtered);
            return maskSensitive(json);
        } catch (Exception e) {
            return "<serialize-failed: " + e.getClass().getSimpleName() + ">";
        }
    }

    /** 安全序列化返回值 */
    private String safeResult(Object result) {
        if (result == null) {
            return "null";
        }
        try {
            return maskSensitive(MAPPER.writeValueAsString(result));
        } catch (Exception e) {
            return "<serialize-failed: " + e.getClass().getSimpleName() + ">";
        }
    }

    /** 对 JSON 字符串中的敏感字段值脱敏 */
    private String maskSensitive(String json) {
        if (json == null || json.isEmpty()) {
            return json;
        }
        String masked = json;
        for (String key : SENSITIVE_KEYS) {
            // 匹配 "key":"value" 或 "key":value，值替换为 ***
            masked = masked.replaceAll(
                    "(?i)(\"[^\"]*" + key + "[^\"]*\"\\s*:\\s*)\"[^\"]*\"",
                    "$1\"***\"");
        }
        return masked;
    }

    /** 超长字符串截断 */
    private String truncate(String s, int max) {
        if (s == null) {
            return "null";
        }
        return s.length() > max ? s.substring(0, max) + "...(truncated)" : s;
    }
}
