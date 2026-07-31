package org.lanjing.shaveriot.smartshaver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.lanjing.shaveriot.smartshaver.dto.AssetGroupResponse;
import org.lanjing.shaveriot.smartshaver.dto.AssetInfo;
import org.lanjing.shaveriot.smartshaver.entity.UserAsset;
import org.lanjing.shaveriot.smartshaver.mapper.UserAssetMapper;
import org.lanjing.shaveriot.smartshaver.service.AssetService;
import org.lanjing.shaveriot.smartshaver.service.FileStorageService;
import org.lanjing.shaveriot.smartshaver.util.BusinessException;
import org.lanjing.shaveriot.smartshaver.util.ErrorInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AssetServiceImpl extends ServiceImpl<UserAssetMapper, UserAsset> implements AssetService {

    @Autowired
    private FileStorageService fileStorageService;

    @Value("${shaver.asset.max-per-tab}")
    private int maxPerTab;

    @Override
    public Object list(String openid, String type) {
        if (StringUtils.isEmpty(type)) {
            // 分组返回
            List<UserAsset> all = list(new LambdaQueryWrapper<UserAsset>()
                    .eq(UserAsset::getOpenid, openid)
                    .orderByDesc(UserAsset::getCreateTime));
            AssetGroupResponse resp = new AssetGroupResponse();
            resp.setAnimations(all.stream()
                    .filter(a -> UserAsset.TYPE_ANIMATION.equals(a.getType()))
                    .map(AssetInfo::new)
                    .collect(Collectors.toList()));
            resp.setImages(all.stream()
                    .filter(a -> UserAsset.TYPE_IMAGE.equals(a.getType()))
                    .map(AssetInfo::new)
                    .collect(Collectors.toList()));
            return resp;
        }
        validateType(type);
        List<UserAsset> assets = list(new LambdaQueryWrapper<UserAsset>()
                .eq(UserAsset::getOpenid, openid)
                .eq(UserAsset::getType, type)
                .orderByDesc(UserAsset::getCreateTime));
        return assets.stream().map(AssetInfo::new).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AssetInfo upload(String openid, MultipartFile file, String type) {
        validateType(type);
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorInfo.COMMON_PARAM_INVALID);
        }
        long count = count(new LambdaQueryWrapper<UserAsset>()
                .eq(UserAsset::getOpenid, openid)
                .eq(UserAsset::getType, type));
        if (count >= maxPerTab) {
            log.warn("[BIZ] 素材上传失败-超过上限 user={} type={} 已有={}", openid, type, count);
            throw new BusinessException(ErrorInfo.BIZ_ASSET_LIMIT);
        }
        String url;
        try {
            url = fileStorageService.storeImage(file, type);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[BIZ] 素材上传异常 user={} type={}", openid, type, e);
            throw new BusinessException(ErrorInfo.BIZ_ASSET_UPLOAD_FAIL);
        }
        UserAsset asset = new UserAsset();
        asset.setOpenid(openid);
        asset.setType(type);
        asset.setUrl(url);
        asset.setFileName(file.getOriginalFilename());
        asset.setFileSize(file.getSize());
        save(asset);
        log.info("[BIZ] 素材上传成功 user={} type={} assetId={} size={}B", openid, type, asset.getId(), file.getSize());
        return new AssetInfo(asset);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AssetInfo replace(String openid, String imageId, MultipartFile file, String type) {
        validateType(type);
        if (file == null || file.isEmpty() || StringUtils.isEmpty(imageId)) {
            throw new BusinessException(ErrorInfo.COMMON_PARAM_INVALID);
        }
        UserAsset asset = requireOwned(openid, imageId);
        if (!type.equals(asset.getType())) {
            throw new BusinessException(ErrorInfo.BIZ_ASSET_TYPE_INVALID);
        }
        // 存新文件
        String url;
        try {
            url = fileStorageService.storeImage(file, type);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[BIZ] 素材替换异常 user={} assetId={}", openid, imageId, e);
            throw new BusinessException(ErrorInfo.BIZ_ASSET_UPLOAD_FAIL);
        }
        // 删旧文件
        fileStorageService.deleteQuietly(asset.getUrl());
        asset.setUrl(url);
        asset.setFileName(file.getOriginalFilename());
        asset.setFileSize(file.getSize());
        updateById(asset);
        log.info("[BIZ] 素材替换成功 user={} type={} assetId={} size={}B", openid, type, imageId, file.getSize());
        return new AssetInfo(asset);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String openid, String imageId, String type) {
        if (StringUtils.isEmpty(imageId) || StringUtils.isEmpty(type)) {
            throw new BusinessException(ErrorInfo.COMMON_PARAM_INVALID);
        }
        validateType(type);
        UserAsset asset = requireOwned(openid, imageId);
        fileStorageService.deleteQuietly(asset.getUrl());
        removeById(imageId);
        log.info("[BIZ] 素材删除成功 user={} type={} assetId={}", openid, type, imageId);
    }

    private void validateType(String type) {
        if (!UserAsset.TYPE_ANIMATION.equals(type) && !UserAsset.TYPE_IMAGE.equals(type)) {
            throw new BusinessException(ErrorInfo.BIZ_ASSET_TYPE_INVALID);
        }
    }

    private UserAsset requireOwned(String openid, String imageId) {
        UserAsset asset = getById(imageId);
        if (asset == null || !openid.equals(asset.getOpenid())) {
            throw new BusinessException(ErrorInfo.BIZ_ASSET_NOT_EXISTS);
        }
        return asset;
    }
}
