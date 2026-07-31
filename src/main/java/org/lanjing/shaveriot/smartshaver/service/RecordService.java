package org.lanjing.shaveriot.smartshaver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.lanjing.shaveriot.smartshaver.dto.RecordInfo;
import org.lanjing.shaveriot.smartshaver.entity.Recording;
import org.springframework.web.multipart.MultipartFile;

public interface RecordService extends IService<Recording> {

    /**
     * 上传录音。一个设备最多一条录音，重复上传覆盖旧的（含磁盘文件）。
     *
     * @return 当前录音信息
     */
    RecordInfo upload(String openid, String deviceId, MultipartFile file, String waveform);

    /**
     * 删除指定设备下的录音。
     */
    void delete(String openid, String recordId, String deviceId);
}
