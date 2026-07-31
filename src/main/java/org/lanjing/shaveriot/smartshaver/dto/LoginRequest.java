package org.lanjing.shaveriot.smartshaver.dto;

import lombok.Data;

@Data
public class LoginRequest {
    /** wx.login() 返回的 code */
    private String code;
    /** 用户昵称，首次登录用于初始化用户名 */
    private String nickname;
}
