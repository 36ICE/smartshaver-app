package org.lanjing.shaveriot.smartshaver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户素材表。按 openid + type 隔离，type 取值 animation / image。
 */
@Data
@TableName("user_asset")
public class UserAsset {

    /** 素材类型：动画 */
    public static final String TYPE_ANIMATION = "animation";
    /** 素材类型：图片 */
    public static final String TYPE_IMAGE = "image";

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    private String openid;
    /** animation / image */
    private String type;
    /** 素材相对路径，如 /uploads/image/2024/xxx.png */
    private String url;
    private String fileName;
    private Long fileSize;
    private Date createTime;
    private Date updateTime;
}
