package org.lanjing.shaveriot.smartshaver.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.lanjing.shaveriot.smartshaver.entity.Device;

import java.util.Date;

/**
 * 设备信息响应（列表 / 详情共用）。内联当前唯一录音。
 */
@Data
public class DeviceInfo {

    private String deviceId;
    private String type;
    private String name;
    private String model;
    private String serialNumber;
    private String macAddress;
    private String firmwareVersion;
    private String hardwareVersion;
    private Integer batteryLevel;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date lastOnlineTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date bindTime;

    /** 设备详情页路径 */
    private String detailPage;

    /** 当前唯一录音，无录音时为 null */
    private RecordInfo recording;

    public DeviceInfo(Device device) {
        if (device == null) {
            return;
        }
        this.deviceId = device.getDeviceId();
        this.type = device.getType();
        this.name = device.getName();
        this.model = device.getModel();
        this.serialNumber = device.getSerialNumber();
        this.macAddress = device.getMacAddress();
        this.firmwareVersion = device.getFirmwareVersion();
        this.hardwareVersion = device.getHardwareVersion();
        this.batteryLevel = device.getBatteryLevel();
        this.status = device.getStatus();
        this.lastOnlineTime = device.getLastOnlineTime();
        this.bindTime = device.getBindTime();
        this.detailPage = "/pages/device/detail";
    }
}
