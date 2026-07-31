package org.lanjing.shaveriot.smartshaver.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.lanjing.shaveriot.smartshaver.entity.Recording;

import java.util.Collections;
import java.util.List;

/**
 * 录音信息响应。waveform 反序列化为数组返回。
 */
@Data
@Slf4j
public class RecordInfo {

    private String recordId;
    private String url;
    private Object waveform;
    private Long duration;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public RecordInfo() {
    }

    public RecordInfo(Recording recording) {
        if (recording == null) {
            return;
        }
        this.recordId = recording.getId();
        this.url = recording.getUrl();
        this.duration = recording.getDuration();
        // waveform 在 DB 中以 JSON 字符串存储，尝试反序列化为数组
        if (StringUtils.isBlank(recording.getWaveform())) {
            this.waveform = Collections.emptyList();
        } else {
            try {
                this.waveform = MAPPER.readValue(recording.getWaveform(), List.class);
            } catch (Exception e) {
                log.warn("waveform 解析失败，原样返回字符串: {}", recording.getWaveform(), e);
                this.waveform = recording.getWaveform();
            }
        }
    }
}
