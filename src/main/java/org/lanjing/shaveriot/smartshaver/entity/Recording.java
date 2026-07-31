package org.lanjing.shaveriot.smartshaver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 录音表。device_id 上加唯一约束，强制「一设备一录音」。
 * <p>
 * waveform 以 JSON 字符串存储。
 */
@Data
@TableName("recording")
public class Recording {

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    private String deviceId;
    /** 录音文件相对路径，如 /uploads/record/2024/xxx.mp3 */
    private String url;
    /** 音波数据 JSON 字符串 */
    private String waveform;
    /** 录音时长（毫秒） */
    private Long duration;
    /** 文件大小（字节） */
    private Long fileSize;
    private Date createTime;
    private Date updateTime;
}
