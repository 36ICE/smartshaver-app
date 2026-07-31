package org.lanjing.shaveriot.smartshaver.dto;

import lombok.Data;
import org.lanjing.shaveriot.smartshaver.entity.UserAsset;

/**
 * 素材信息响应。
 */
@Data
public class AssetInfo {

    private String imageId;
    private String url;
    private String type;

    public AssetInfo() {
    }

    public AssetInfo(UserAsset asset) {
        if (asset == null) {
            return;
        }
        this.imageId = asset.getId();
        this.url = asset.getUrl();
        this.type = asset.getType();
    }
}
