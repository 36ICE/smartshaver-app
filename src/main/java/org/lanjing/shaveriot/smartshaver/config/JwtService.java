package org.lanjing.shaveriot.smartshaver.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

/**
 * JWT 生成与校验。
 * <p>
 * 注意：与 elebike 不同，本项目签发的是 <b>裸 JWT</b>（不带 {@code Bearer } 前缀），
 * 因为 device-api.md 约定 {@code Authorization: <token>} 直接传裸 token。
 */
@Component
@Slf4j
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    private SecretKey signingKey() {
        // secret 配置项直接作为 HMAC 密钥的字节
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * 生成裸 JWT（无 Bearer 前缀），subject 为 openid。
     */
    public String generateToken(String openid) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);
        return Jwts.builder()
                .setSubject(openid)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(signingKey())
                .compact();
    }

    /**
     * 从裸 token 中解析 openid。
     */
    public String getOpenidFromToken(String token) {
        if (StringUtils.isEmpty(token)) {
            // 未登录是业务常态，降为 DEBUG 避免污染 error.log
            log.debug("未提供Token");
            return null;
        }
        return Jwts.parserBuilder()
                .setSigningKey(signingKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }
}
