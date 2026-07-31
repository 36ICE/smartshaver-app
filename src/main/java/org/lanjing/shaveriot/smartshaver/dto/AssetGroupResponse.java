package org.lanjing.shaveriot.smartshaver.dto;

import lombok.Data;

import java.util.List;

/**
 * 素材分组响应（不传 type 时使用）。
 */
@Data
public class AssetGroupResponse {
    private List<AssetInfo> animations;
    private List<AssetInfo> images;
}
