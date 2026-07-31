package org.lanjing.shaveriot.smartshaver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.lanjing.shaveriot.smartshaver.dto.DeviceBindRequest;
import org.lanjing.shaveriot.smartshaver.dto.DeviceIdRequest;
import org.lanjing.shaveriot.smartshaver.dto.DeviceInfo;
import org.lanjing.shaveriot.smartshaver.dto.DeviceUpdateRequest;
import org.lanjing.shaveriot.smartshaver.service.DeviceService;
import org.lanjing.shaveriot.smartshaver.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Tag(name = "设备管理", description = "剃须刀设备绑定 / 查询 / 上报")
@RestController
@RequestMapping("/api/device")
@Slf4j
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private HttpServletRequest request;

    private String openid() {
        return (String) request.getAttribute("openid");
    }

    @Operation(summary = "绑定设备")
    @PostMapping("/bind")
    public ApiResponse<String> bind(@RequestBody DeviceBindRequest req) {
        log.info("用户 {} 绑定设备 {}", openid(), req == null ? null : req.getDeviceId());
        deviceService.bind(openid(), req);
        return ApiResponse.success("绑定成功");
    }

    @Operation(summary = "解绑设备")
    @PostMapping("/unbind")
    public ApiResponse<String> unbind(@RequestBody DeviceIdRequest req) {
        log.info("用户 {} 解绑设备 {}", openid(), req == null ? null : req.getDeviceId());
        deviceService.unbind(openid(), req.getDeviceId());
        return ApiResponse.success("解绑成功");
    }

    @Operation(summary = "获取当前用户设备列表")
    @GetMapping("/list")
    public ApiResponse<List<DeviceInfo>> list() {
        List<DeviceInfo> devices = deviceService.listByOpenid(openid());
        return ApiResponse.success(devices);
    }

    @Operation(summary = "获取设备详情")
    @GetMapping("/detail")
    public ApiResponse<DeviceInfo> detail(@RequestParam String deviceId) {
        DeviceInfo info = deviceService.detail(openid(), deviceId);
        return ApiResponse.success(info);
    }

    @Operation(summary = "上报/更新设备信息")
    @PostMapping("/update")
    public ApiResponse<String> update(@RequestBody DeviceUpdateRequest req) {
        log.info("用户 {} 更新设备 {}", openid(), req == null ? null : req.getDeviceId());
        deviceService.update(openid(), req);
        return ApiResponse.success("更新成功");
    }
}
