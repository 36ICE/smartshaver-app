package org.lanjing.shaveriot.smartshaver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Date;

/**
 * 用户表。openid 由微信登录换取，密码默认加密存储（兼容 elebike 风格）。
 */
@Data
@TableName("user")
public class User {

    public static final String DEFAULT_PASSWORD = "111111";
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    public User() {
    }

    public User(String openid) {
        this.openid = openid;
        this.name = "微信用户";
        this.password = ENCODER.encode(DEFAULT_PASSWORD);
    }

    public User(String openid, String name) {
        this.openid = openid;
        this.name = (name == null || name.isEmpty()) ? "微信用户" : name;
        this.password = ENCODER.encode(DEFAULT_PASSWORD);
    }

    @TableId(type = IdType.AUTO)
    private Long id;
    private String openid;
    private String name;
    private String avatar;
    private String password;
    private Date createTime;
    private Date updateTime;
}
