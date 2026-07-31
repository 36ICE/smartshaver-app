package org.lanjing.shaveriot.smartshaver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 录音删除响应：明确返回 recording: null。
 */
@Data
@AllArgsConstructor
public class RecordingNullResponse {
    private RecordInfo recording;
}
