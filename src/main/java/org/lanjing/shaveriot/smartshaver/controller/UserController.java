package org.lanjing.shaveriot.smartshaver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.lanjing.shaveriot.smartshaver.dto.ChangeNameRequest;
import org.lanjing.shaveriot.smartshaver.dto.LoginRequest;
import org.lanjing.shaveriot.smartshaver.dto.LoginResponse;
import org.lanjing.shaveriot.smartshaver.entity.User;
import org.lanjing.shaveriot.smartshaver.service.UserService;
import org.lanjing.shaveriot.smartshaver.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Tag(name = "用户管理", description = "登录、用户信息")
@RestController
@RequestMapping("/api/user")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private HttpServletRequest request;

    /**
     * 微信登录（未配置 appid/secret 时进入 dev mock 模式）。
     */
    @Operation(summary = "微信登录")
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest req) {
        log.info("登录请求 IP: {}", request.getRemoteAddr());
        LoginResponse resp = userService.login(req);
        return ApiResponse.success(resp);
    }

    /**
     * 获取当前用户信息。
     */
    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public ApiResponse<Map<String, Object>> info() {
        String openid = (String) request.getAttribute("openid");
        User user = userService.requireUser(openid);
        Map<String, Object> data = new HashMap<>();
        data.put("openid", user.getOpenid());
        data.put("name", user.getName());
        data.put("avatar", user.getAvatar());
        return ApiResponse.success(data);
    }

    /**
     * 修改用户名。
     */
    @Operation(summary = "修改用户名")
    @PostMapping("/change_name")
    public ApiResponse<String> changeName(@RequestBody ChangeNameRequest req) {
        String openid = (String) request.getAttribute("openid");
        userService.changeName(openid, req.getName());
        log.info("用户 {} 修改用户名", openid);
        return ApiResponse.success("用户名修改成功");
    }
}
