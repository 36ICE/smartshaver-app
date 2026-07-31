package org.lanjing.shaveriot.smartshaver.config;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.lanjing.shaveriot.smartshaver.util.BusinessException;
import org.lanjing.shaveriot.smartshaver.util.ErrorInfo;

/**
 * JWT 拦截器：从请求头 {@code Authorization} 取裸 token，解析出 openid 放入请求属性。
 */
@Component
@Slf4j
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtService jwtService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String userIP = request.getRemoteAddr();
        String token = request.getHeader("Authorization");
        log.info("User IP: {}, uri: {}", userIP, request.getRequestURI());
        try {
            String openid = jwtService.getOpenidFromToken(token);
            if (openid == null) {
                throw new BusinessException(ErrorInfo.AUTH_TOKEN_INVALID);
            }
            request.setAttribute("openid", openid);
            return true;
        } catch (ExpiredJwtException e) {
            log.error("Token 已过期", e);
            throw new BusinessException(ErrorInfo.AUTH_TOKEN_EXPIRED);
        } catch (JwtException e) {
            log.error("Token 无效", e);
            throw new BusinessException(ErrorInfo.AUTH_TOKEN_INVALID);
        }
    }
}
