package org.lanjing.shaveriot.smartshaver.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.lanjing.shaveriot.smartshaver.config.JwtService;
import org.lanjing.shaveriot.smartshaver.dto.LoginRequest;
import org.lanjing.shaveriot.smartshaver.dto.LoginResponse;
import org.lanjing.shaveriot.smartshaver.dto.WeChatSessionResponse;
import org.lanjing.shaveriot.smartshaver.entity.User;
import org.lanjing.shaveriot.smartshaver.mapper.UserMapper;
import org.lanjing.shaveriot.smartshaver.util.BusinessException;
import org.lanjing.shaveriot.smartshaver.util.ErrorInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * 用户服务：微信登录（含 dev mock 模式）、用户信息、改名。
 */
@Service
@Slf4j
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${wechat.appid:}")
    private String appId;

    @Value("${wechat.secret:}")
    private String secret;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /**
     * 微信登录。未配置 appid/secret 时进入 mock 模式：直接用 code 当作 openid 发放 token。
     */
    public LoginResponse login(LoginRequest req) {
        if (req == null || StringUtils.isEmpty(req.getCode())) {
            throw new BusinessException(ErrorInfo.COMMON_PARAM_INVALID);
        }
        String nickname = req.getNickname();
        boolean mockMode = StringUtils.isEmpty(appId) || StringUtils.isEmpty(secret);
        String openid;
        if (mockMode) {
            // dev mock：把 code 当作 openid
            openid = req.getCode();
            log.warn("[BIZ] 登录走 DEV MOCK 模式，code 作为 openid: {}", openid);
        } else {
            openid = wxLogin(req.getCode());
        }
        if (StringUtils.isEmpty(openid)) {
            throw new BusinessException(ErrorInfo.COMMON_WX_LOGIN_FAIL);
        }

        boolean newUser = !isExist(openid);
        if (newUser) {
            userMapper.insert(new User(openid, nickname));
        }
        User user = findByOpenid(openid);
        String token = jwtService.generateToken(openid);
        log.info("[BIZ] 用户登录成功 openid={} newUser={} mock={}", openid, newUser, mockMode);
        return new LoginResponse(token, openid, user.getName());
    }

    /**
     * 调用微信 jscode2session 换取 openid。
     */
    private String wxLogin(String code) {
        String url = "https://api.weixin.qq.com/sns/jscode2session?"
                + "appid=" + appId
                + "&secret=" + secret
                + "&js_code=" + code
                + "&grant_type=authorization_code";
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            WeChatSessionResponse session = MAPPER.readValue(response.getBody(), WeChatSessionResponse.class);
            if (session == null || session.hasError()) {
                log.error("微信登录失败: {}", session == null ? "null" : session.getErrmsg());
                throw new BusinessException(ErrorInfo.COMMON_WX_LOGIN_FAIL);
            }
            return session.getOpenid();
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("微信登录异常", e);
            throw new BusinessException(ErrorInfo.COMMON_WX_LOGIN_FAIL);
        }
    }

    public User findByOpenid(String openid) {
        return userMapper.selectByOpenid(openid);
    }

    public boolean isExist(String openid) {
        return userMapper.selectByOpenid(openid) != null;
    }

    /**
     * 修改用户名。
     */
    public void changeName(String openid, String name) {
        if (StringUtils.isEmpty(name)) {
            throw new BusinessException(ErrorInfo.COMMON_PARAM_INVALID);
        }
        User user = requireUser(openid);
        user.setName(name);
        userMapper.updateByOpenid(user);
    }

    /**
     * 校验用户存在，否则抛业务异常。
     */
    public User requireUser(String openid) {
        User user = userMapper.selectByOpenid(openid);
        if (user == null) {
            throw new BusinessException(ErrorInfo.AUTH_TOKEN_INVALID);
        }
        return user;
    }
}
