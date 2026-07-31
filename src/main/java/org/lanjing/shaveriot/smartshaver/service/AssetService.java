package org.lanjing.shaveriot.smartshaver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.lanjing.shaveriot.smartshaver.dto.AssetGroupResponse;
import org.lanjing.shaveriot.smartshaver.dto.AssetInfo;
import org.lanjing.shaveriot.smartshaver.entity.UserAsset;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AssetService extends IService<UserAsset> {

    /**
     * 查询素材。type 为空返回分组；否则返回该类型数组。
     */
    Object list(String openid, String type);

    /**
     * 新增素材（校验每个 tab ≤ 4）。
     */
    AssetInfo upload(String openid, MultipartFile file, String type);

    /**
     * 替换素材（删旧文件 + 存新文件）。
     */
    AssetInfo replace(String openid, String imageId, MultipartFile file, String type);

    /**
     * 删除素材。
     */
    void delete(String openid, String imageId, String type);
}
