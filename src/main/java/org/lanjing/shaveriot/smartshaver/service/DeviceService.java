package org.lanjing.shaveriot.smartshaver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.lanjing.shaveriot.smartshaver.dto.DeviceBindRequest;
import org.lanjing.shaveriot.smartshaver.dto.DeviceInfo;
import org.lanjing.shaveriot.smartshaver.dto.DeviceUpdateRequest;
import org.lanjing.shaveriot.smartshaver.entity.Device;

import java.util.List;

public interface DeviceService extends IService<Device> {

    /** 绑定设备 */
    void bind(String openid, DeviceBindRequest req);

    /** 解绑设备（级联删除录音） */
    void unbind(String openid, String deviceId);

    /** 当前用户设备列表（含录音） */
    List<DeviceInfo> listByOpenid(String openid);

    /** 设备详情（含录音） */
    DeviceInfo detail(String openid, String deviceId);

    /** 上报 / 更新设备信息 */
    void update(String openid, DeviceUpdateRequest req);
}
