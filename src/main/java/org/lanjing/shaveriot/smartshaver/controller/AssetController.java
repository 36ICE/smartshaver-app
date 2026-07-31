package org.lanjing.shaveriot.smartshaver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.lanjing.shaveriot.smartshaver.dto.AssetDeleteRequest;
import org.lanjing.shaveriot.smartshaver.dto.AssetInfo;
import org.lanjing.shaveriot.smartshaver.service.AssetService;
import org.lanjing.shaveriot.smartshaver.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

@Tag(name = "素材管理", description = "用户动画 / 图片素材")
@RestController
@RequestMapping("/api/image")
@Slf4j
public class AssetController {

    @Autowired
    private AssetService assetService;

    @Autowired
    private HttpServletRequest request;

    private String openid() {
        return (String) request.getAttribute("openid");
    }

    /**
     * 获取当前用户素材列表。type 为空返回分组，否则返回该类型数组。
     */
    @Operation(summary = "获取当前用户素材列表")
    @GetMapping("/list")
    public ApiResponse<Object> list(@RequestParam(value = "type", required = false) String type) {
        Object data = assetService.list(openid(), type);
        return ApiResponse.success(data);
    }

    @Operation(summary = "新增素材")
    @PostMapping("/upload")
    public ApiResponse<AssetInfo> upload(@RequestParam("file") MultipartFile file,
                                         @RequestParam("type") String type) {
        log.info("用户 {} 上传素材 类型 {}", openid(), type);
        AssetInfo info = assetService.upload(openid(), file, type);
        return ApiResponse.success(info);
    }

    @Operation(summary = "替换素材")
    @PostMapping("/replace")
    public ApiResponse<AssetInfo> replace(@RequestParam("file") MultipartFile file,
                                          @RequestParam("imageId") String imageId,
                                          @RequestParam("type") String type) {
        log.info("用户 {} 替换素材 {} 类型 {}", openid(), imageId, type);
        AssetInfo info = assetService.replace(openid(), imageId, file, type);
        return ApiResponse.success(info);
    }

    @Operation(summary = "删除素材")
    @PostMapping("/delete")
    public ApiResponse<String> delete(@RequestBody AssetDeleteRequest req) {
        log.info("用户 {} 删除素材 {} 类型 {}", openid(), req.getImageId(), req.getType());
        assetService.delete(openid(), req.getImageId(), req.getType());
        return ApiResponse.success("删除成功");
    }
}
