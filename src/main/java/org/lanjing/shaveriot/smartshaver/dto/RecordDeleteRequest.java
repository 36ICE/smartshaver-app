package org.lanjing.shaveriot.smartshaver.dto;

import lombok.Data;

@Data
public class RecordDeleteRequest {
    private String recordId;
    private String deviceId;
}
