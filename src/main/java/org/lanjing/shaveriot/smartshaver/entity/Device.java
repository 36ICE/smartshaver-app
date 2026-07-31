package org.lanjing.shaveriot.smartshaver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 剃须刀设备表。device_id 为设备出厂唯一编号，作为主键。
 */
@Data
@TableName("device")
public class Device {

    /** 剃须刀设备类型标识 */
    public static final String TYPE_SHAYER = "shaver";

    @TableId(type = IdType.INPUT)
    private String deviceId;
    /** 车主 openid */
    private String openid;
    private String name;
    /** 设备类型，剃须刀固定 shaver */
    private String type;
    private String model;
    private String serialNumber;
    private String macAddress;
    private String firmwareVersion;
    private String hardwareVersion;
    /** 电量百分比 0-100 */
    private Integer batteryLevel;
    /** 0 离线 / 1 在线 */
    private Integer status;
    private Date lastOnlineTime;
    private Date bindTime;
    private Date createTime;
    private Date updateTime;
}
