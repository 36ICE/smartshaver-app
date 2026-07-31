package org.lanjing.shaveriot.smartshaver.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 微信 jscode2session 响应。
 */
@Data
public class WeChatSessionResponse {
    @JsonProperty("openid")
    private String openid;
    @JsonProperty("session_key")
    private String sessionKey;
    @JsonProperty("unionid")
    private String unionid;
    @JsonProperty("errcode")
    private Integer errcode;
    @JsonProperty("errmsg")
    private String errmsg;

    public boolean hasError() {
        return errcode != null && errcode != 0;
    }
}
