package org.lanjing.shaveriot.smartshaver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.lanjing.shaveriot.smartshaver.dto.RecordDeleteRequest;
import org.lanjing.shaveriot.smartshaver.dto.RecordInfo;
import org.lanjing.shaveriot.smartshaver.dto.RecordingNullResponse;
import org.lanjing.shaveriot.smartshaver.service.RecordService;
import org.lanjing.shaveriot.smartshaver.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

@Tag(name = "录音管理", description = "设备录音上传 / 删除")
@RestController
@RequestMapping("/api/record")
@Slf4j
public class RecordController {

    @Autowired
    private RecordService recordService;

    @Autowired
    private HttpServletRequest request;

    private String openid() {
        return (String) request.getAttribute("openid");
    }

    /**
     * 上传录音。一设备一录音，重复上传覆盖旧的。
     */
    @Operation(summary = "上传录音")
    @PostMapping("/upload")
    public ApiResponse<RecordInfo> upload(@RequestParam("file") MultipartFile file,
                                          @RequestParam("deviceId") String deviceId,
                                          @RequestParam("waveform") String waveform) {
        log.info("用户 {} 上传录音 设备 {}", openid(), deviceId);
        RecordInfo info = recordService.upload(openid(), deviceId, file, waveform);
        return ApiResponse.success(info);
    }

    /**
     * 删除录音。删除后设备 recording 为 null。
     */
    @Operation(summary = "删除录音")
    @PostMapping("/delete")
    public ApiResponse<RecordingNullResponse> delete(@RequestBody RecordDeleteRequest req) {
        log.info("用户 {} 删除录音 {} 设备 {}", openid(), req.getRecordId(), req.getDeviceId());
        recordService.delete(openid(), req.getRecordId(), req.getDeviceId());
        return ApiResponse.success(new RecordingNullResponse(null));
    }
}
