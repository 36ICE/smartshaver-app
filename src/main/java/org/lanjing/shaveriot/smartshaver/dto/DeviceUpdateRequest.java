package org.lanjing.shaveriot.smartshaver.dto;

import lombok.Data;

@Data
public class DeviceUpdateRequest {
    private String deviceId;
    private String name;
    private String macAddress;
    private String firmwareVersion;
    private String hardwareVersion;
    private Integer batteryLevel;
    private Integer status;
}
