package org.lanjing.shaveriot.smartshaver.controller;

import org.lanjing.shaveriot.smartshaver.util.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查端点。供 Docker HEALTHCHECK / 部署脚本探活使用。
 * <p>
 * 不走鉴权、不记访问日志（TraceIdFilter 跳过 /health）、不触发任何业务逻辑，
 * 避免探活请求污染业务日志。
 */
@RestController
public class HealthController {

    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        return ApiResponse.success(data);
    }
}
