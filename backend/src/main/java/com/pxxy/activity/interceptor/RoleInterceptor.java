package com.pxxy.activity.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pxxy.activity.annotation.RequireRole;
import com.pxxy.activity.common.Result;
import com.pxxy.activity.common.ResultCode;
import com.pxxy.activity.util.LoginUser;
import com.pxxy.activity.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * 角色权限拦截器
 * <p>
 * 校验 @RequireRole 注解声明的角色要求
 *
 * @author pxxy
 */
@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        // 未标注则放行（仅需登录即可）
        if (requireRole == null || requireRole.value().length == 0) {
            return true;
        }

        LoginUser user = UserContext.get();
        if (user == null) {
            return reject(response, ResultCode.UNAUTHORIZED);
        }

        boolean allowed = Arrays.stream(requireRole.value()).anyMatch(r -> r == user.getRole());
        if (!allowed) {
            return reject(response, ResultCode.FORBIDDEN);
        }
        return true;
    }

    private boolean reject(HttpServletResponse response, ResultCode resultCode) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(resultCode)));
        return false;
    }
}
