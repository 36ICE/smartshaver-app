package org.lanjing.shaveriot.smartshaver.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

/**
 * 请求链路追踪 Filter。
 * <p>
 * 职责：
 * 1. 为每个 HTTP 请求生成 8 位 traceId（或透传客户端 X-Trace-Id），写入 MDC，
 *    使该请求穿过 Controller→Service→Mapper 的所有日志都能靠 [traceId=xxxxxxxx] 串起来。
 * 2. 请求结束时记录一行访问摘要：方法、URI、状态码、耗时、客户端 IP。
 * <p>
 * 优先级设为最高（Order(1)），确保 traceId 在其它 Filter/Interceptor 之前就绪。
 */
@Component
@Order(1)
public class TraceIdFilter implements Filter {

    /** 专用 logger "API"：日志进 api.log（additivity=false 不进 app.log） */
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger("API");

    /** MDC 中 traceId 的 key */
    public static final String MDC_TRACE_ID = "traceId";
    /** 客户端透传 traceId 的请求头 */
    public static final String HEADER_TRACE_ID = "X-Trace-Id";

    /** 不记录访问摘要的路径（静态资源、健康检查、文档） */
    private static final String[] SKIP_URIS = {"/uploads/", "/swagger", "/v3/api-docs", "/webjars/", "/health"};

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        // 1. 生成或透传 traceId，写入 MDC
        String traceId = request.getHeader(HEADER_TRACE_ID);
        if (StringUtils.isBlank(traceId)) {
            traceId = generateTraceId();
        }
        org.slf4j.MDC.put(MDC_TRACE_ID, traceId);
        // 回写响应头，方便前端/运维关联
        response.setHeader(HEADER_TRACE_ID, traceId);

        long start = System.currentTimeMillis();
        try {
            chain.doFilter(req, resp);
        } finally {
            // 2. 记录访问摘要（排除静态资源/文档）
            String uri = request.getRequestURI();
            if (!isSkipped(uri)) {
                long cost = System.currentTimeMillis() - start;
                int status = response.getStatus();
                String ip = getClientIp(request);
                String qs = request.getQueryString();
                String fullUri = StringUtils.isBlank(qs) ? uri : uri + "?" + qs;
                log.info("[ACCESS] {} {} -> {} ({}ms) ip={} traceId={}",
                        request.getMethod(), fullUri, status, cost, ip, traceId);
            }
            // 3. 清理 MDC，防止线程池复用导致 traceId 串号
            org.slf4j.MDC.remove(MDC_TRACE_ID);
        }
    }

    /** 生成 8 位短 traceId（UUID 取前 8 位） */
    private String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    /** 获取客户端真实 IP（穿透常见代理头） */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // X-Forwarded-For 可能是 "client, proxy1, proxy2"，取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /** 判断该 URI 是否跳过访问日志 */
    private boolean isSkipped(String uri) {
        if (uri == null) {
            return true;
        }
        for (String skip : SKIP_URIS) {
            if (uri.startsWith(skip)) {
                return true;
            }
        }
        return false;
    }
}
