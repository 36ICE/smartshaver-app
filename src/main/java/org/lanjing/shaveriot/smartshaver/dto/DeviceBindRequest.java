package org.lanjing.shaveriot.smartshaver.dto;

import lombok.Data;

@Data
public class DeviceBindRequest {
    private String deviceId;
    /** 设备类型，不传默认 shaver（剃须刀） */
    private String type;
    private String name;
    private String model;
    private String serialNumber;
    private String macAddress;
}
