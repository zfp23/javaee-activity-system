package com.pxxy.activity.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pxxy.activity.common.Result;
import com.pxxy.activity.common.ResultCode;
import com.pxxy.activity.util.JwtUtil;
import com.pxxy.activity.util.LoginUser;
import com.pxxy.activity.util.TokenBlacklist;
import com.pxxy.activity.util.UserContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT 认证拦截器
 * <p>
 * 校验请求头中的 Token（含注销黑名单校验），解析后写入 UserContext
 *
 * @author pxxy
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TokenBlacklist tokenBlacklist;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行 OPTIONS 预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader(jwtUtil.getHeader());
        if (token == null || token.isEmpty()) {
            return reject(response, ResultCode.UNAUTHORIZED);
        }

        // 兼容 "Bearer xxx" 格式
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 已注销的 Token 在有效期内也不允许再次访问
        if (tokenBlacklist.contains(token)) {
            return reject(response, ResultCode.UNAUTHORIZED);
        }

        try {
            Claims claims = jwtUtil.parseToken(token);
            Long userId = Long.valueOf(claims.getSubject());
            String username = claims.get("username", String.class);
            Integer role = claims.get("role", Integer.class);
            UserContext.set(new LoginUser(userId, username, role));
            return true;
        } catch (Exception e) {
            return reject(response, ResultCode.UNAUTHORIZED);
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private boolean reject(HttpServletResponse response, ResultCode resultCode) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(resultCode)));
        return false;
    }
}
