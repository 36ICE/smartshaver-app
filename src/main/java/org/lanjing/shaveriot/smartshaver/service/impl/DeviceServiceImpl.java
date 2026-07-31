package org.lanjing.shaveriot.smartshaver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.lanjing.shaveriot.smartshaver.dto.DeviceBindRequest;
import org.lanjing.shaveriot.smartshaver.dto.DeviceInfo;
import org.lanjing.shaveriot.smartshaver.dto.DeviceUpdateRequest;
import org.lanjing.shaveriot.smartshaver.dto.RecordInfo;
import org.lanjing.shaveriot.smartshaver.entity.Device;
import org.lanjing.shaveriot.smartshaver.entity.Recording;
import org.lanjing.shaveriot.smartshaver.mapper.DeviceMapper;
import org.lanjing.shaveriot.smartshaver.mapper.RecordingMapper;
import org.lanjing.shaveriot.smartshaver.service.DeviceService;
import org.lanjing.shaveriot.smartshaver.service.FileStorageService;
import org.lanjing.shaveriot.smartshaver.util.BusinessException;
import org.lanjing.shaveriot.smartshaver.util.ErrorInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Slf4j
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements DeviceService {

    @Autowired
    private RecordingMapper recordingMapper;

    @Autowired
    private FileStorageService fileStorageService;

    @Value("${shaver.device.max-per-user}")
    private int maxPerUser;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bind(String openid, DeviceBindRequest req) {
        if (req == null || StringUtils.isEmpty(req.getDeviceId())) {
            throw new BusinessException(ErrorInfo.COMMON_PARAM_INVALID);
        }
        Device exist = getById(req.getDeviceId());
        if (exist != null) {
            if (!openid.equals(exist.getOpenid())) {
                throw new BusinessException(ErrorInfo.BIZ_DEVICE_BIND_BY_OTHER);
            }
            // 本人已绑定，视为重复绑定直接成功
            return;
        }
        // 设备数量上限
        long count = count(new LambdaQueryWrapper<Device>().eq(Device::getOpenid, openid));
        if (count >= maxPerUser) {
            log.warn("[BIZ] 设备绑定失败-超过上限 user={} 已绑={} 上限={}", openid, count, maxPerUser);
            throw new BusinessException(ErrorInfo.BIZ_DEVICE_BIND_LIMIT);
        }
        Device device = new Device();
        device.setDeviceId(req.getDeviceId());
        device.setOpenid(openid);
        // 设备类型：优先使用请求传入的 type，未传则默认剃须刀（向后兼容）
        device.setType(StringUtils.isEmpty(req.getType()) ? Device.TYPE_SHAYER : req.getType());
        device.setName(StringUtils.isEmpty(req.getName()) ? "智能剃须刀" : req.getName());
        device.setModel(req.getModel());
        device.setSerialNumber(req.getSerialNumber());
        device.setMacAddress(req.getMacAddress());
        device.setStatus(0);
        device.setBindTime(new java.util.Date());
        try {
            save(device);
            log.info("[BIZ] 设备绑定成功 user={} device={} name={}", openid, req.getDeviceId(), device.getName());
        } catch (Exception e) {
            log.error("[BIZ] 设备绑定异常 user={} device={}", openid, req.getDeviceId(), e);
            throw new BusinessException(ErrorInfo.BIZ_DEVICE_BIND_FAIL);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbind(String openid, String deviceId) {
        Device device = requireOwned(openid, deviceId);
        // 删除该设备的录音（磁盘文件 + 记录）
        List<Recording> recordings = recordingMapper.selectList(
                new LambdaQueryWrapper<Recording>().eq(Recording::getDeviceId, deviceId));
        for (Recording rec : recordings) {
            fileStorageService.deleteQuietly(rec.getUrl());
            recordingMapper.deleteById(rec.getId());
        }
        removeById(deviceId);
        log.info("[BIZ] 设备解绑成功 user={} device={} 清理录音={}", openid, deviceId, recordings.size());
    }

    @Override
    public List<DeviceInfo> listByOpenid(String openid) {
        List<Device> devices = list(new LambdaQueryWrapper<Device>().eq(Device::getOpenid, openid));
        List<DeviceInfo> result = new ArrayList<>();
        for (Device device : devices) {
            DeviceInfo info = new DeviceInfo(device);
            info.setRecording(findRecording(device.getDeviceId()));
            result.add(info);
        }
        // 按绑定时间倒序
        result.sort(Comparator.comparing(DeviceInfo::getBindTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    @Override
    public DeviceInfo detail(String openid, String deviceId) {
        Device device = requireOwned(openid, deviceId);
        DeviceInfo info = new DeviceInfo(device);
        info.setRecording(findRecording(deviceId));
        return info;
    }

    @Override
    public void update(String openid, DeviceUpdateRequest req) {
        if (req == null || StringUtils.isEmpty(req.getDeviceId())) {
            throw new BusinessException(ErrorInfo.COMMON_PARAM_INVALID);
        }
        Device device = requireOwned(openid, req.getDeviceId());
        if (StringUtils.isNotEmpty(req.getName())) {
            device.setName(req.getName());
        }
        if (StringUtils.isNotEmpty(req.getMacAddress())) {
            device.setMacAddress(req.getMacAddress());
        }
        if (StringUtils.isNotEmpty(req.getFirmwareVersion())) {
            device.setFirmwareVersion(req.getFirmwareVersion());
        }
        if (StringUtils.isNotEmpty(req.getHardwareVersion())) {
            device.setHardwareVersion(req.getHardwareVersion());
        }
        if (req.getBatteryLevel() != null) {
            device.setBatteryLevel(req.getBatteryLevel());
        }
        if (req.getStatus() != null && req.getStatus() == 1) {
            device.setStatus(1);
            device.setLastOnlineTime(new java.util.Date());
        } else if (req.getStatus() != null) {
            device.setStatus(0);
        }
        updateById(device);
    }

    /**
     * 取当前设备的唯一录音（如有）。
     */
    private RecordInfo findRecording(String deviceId) {
        Recording recording = recordingMapper.selectOne(
                new LambdaQueryWrapper<Recording>().eq(Recording::getDeviceId, deviceId));
        return recording == null ? null : new RecordInfo(recording);
    }

    /**
     * 校验设备存在且属于当前用户。
     */
    private Device requireOwned(String openid, String deviceId) {
        Device device = getById(deviceId);
        if (device == null) {
            throw new BusinessException(ErrorInfo.BIZ_DEVICE_NOT_EXISTS);
        }
        if (!openid.equals(device.getOpenid())) {
            throw new BusinessException(ErrorInfo.BIZ_DEVICE_NOT_BELONG);
        }
        return device;
    }
}
