package org.lanjing.shaveriot.smartshaver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.lanjing.shaveriot.smartshaver.dto.RecordInfo;
import org.lanjing.shaveriot.smartshaver.entity.Device;
import org.lanjing.shaveriot.smartshaver.entity.Recording;
import org.lanjing.shaveriot.smartshaver.mapper.DeviceMapper;
import org.lanjing.shaveriot.smartshaver.mapper.RecordingMapper;
import org.lanjing.shaveriot.smartshaver.service.FileStorageService;
import org.lanjing.shaveriot.smartshaver.service.RecordService;
import org.lanjing.shaveriot.smartshaver.util.BusinessException;
import org.lanjing.shaveriot.smartshaver.util.ErrorInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@Slf4j
public class RecordServiceImpl extends ServiceImpl<RecordingMapper, Recording> implements RecordService {

    @Autowired
    private DeviceMapper deviceMapper;

    @Autowired
    private FileStorageService fileStorageService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RecordInfo upload(String openid, String deviceId, MultipartFile file, String waveform) {
        if (file == null || file.isEmpty() || StringUtils.isEmpty(deviceId)) {
            throw new BusinessException(ErrorInfo.COMMON_PARAM_INVALID);
        }
        // 校验设备归属
        Device device = deviceMapper.selectById(deviceId);
        if (device == null) {
            throw new BusinessException(ErrorInfo.BIZ_DEVICE_NOT_EXISTS);
        }
        if (!openid.equals(device.getOpenid())) {
            throw new BusinessException(ErrorInfo.BIZ_DEVICE_NOT_BELONG);
        }

        // 覆盖旧录音
        List<Recording> oldList = list(new LambdaQueryWrapper<Recording>()
                .eq(Recording::getDeviceId, deviceId));
        for (Recording old : oldList) {
            fileStorageService.deleteQuietly(old.getUrl());
            removeById(old.getId());
        }
        if (!oldList.isEmpty()) {
            log.info("[BIZ] 录音覆盖旧文件 user={} device={} 旧录音数={}", openid, deviceId, oldList.size());
        }

        // 存新文件
        String url;
        try {
            url = fileStorageService.storeRecord(file);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("[BIZ] 录音上传异常 user={} device={}", openid, deviceId, e);
            throw new BusinessException(ErrorInfo.BIZ_RECORD_UPLOAD_FAIL);
        }

        Recording recording = new Recording();
        recording.setDeviceId(deviceId);
        recording.setUrl(url);
        recording.setWaveform(waveform);
        recording.setFileSize(file.getSize());
        save(recording);
        log.info("[BIZ] 录音上传成功 user={} device={} recordId={} size={}B", openid, deviceId, recording.getId(), file.getSize());
        return new RecordInfo(recording);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String openid, String recordId, String deviceId) {
        if (StringUtils.isEmpty(recordId) || StringUtils.isEmpty(deviceId)) {
            throw new BusinessException(ErrorInfo.COMMON_PARAM_INVALID);
        }
        Device device = deviceMapper.selectById(deviceId);
        if (device == null || !openid.equals(device.getOpenid())) {
            throw new BusinessException(ErrorInfo.BIZ_DEVICE_NOT_BELONG);
        }
        Recording recording = getById(recordId);
        if (recording == null || !deviceId.equals(recording.getDeviceId())) {
            throw new BusinessException(ErrorInfo.BIZ_RECORD_NOT_EXISTS);
        }
        fileStorageService.deleteQuietly(recording.getUrl());
        removeById(recordId);
        log.info("[BIZ] 录音删除成功 user={} device={} recordId={}", openid, deviceId, recordId);
    }
}
