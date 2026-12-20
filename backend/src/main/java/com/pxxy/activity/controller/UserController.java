package com.pxxy.activity.controller;

import com.pxxy.activity.annotation.RequireRole;
import com.pxxy.activity.common.Result;
import com.pxxy.activity.dto.LoginDTO;
import com.pxxy.activity.dto.RegisterDTO;
import com.pxxy.activity.service.UserService;
import com.pxxy.activity.util.JwtUtil;
import com.pxxy.activity.util.TokenBlacklist;
import com.pxxy.activity.vo.LoginVO;
import com.pxxy.activity.vo.UserVO;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户接口
 *
 * @author pxxy
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private TokenBlacklist tokenBlacklist;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    /**
     * 注销登录：将当前 Token 加入黑名单，注销后旧 Token 再次请求将返回 401
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String token = request.getHeader(jwtUtil.getHeader());
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token != null && !token.isEmpty()) {
            try {
                Claims claims = jwtUtil.parseToken(token);
                long expireAt = claims.getExpiration() != null
                        ? claims.getExpiration().getTime()
                        : System.currentTimeMillis();
                tokenBlacklist.add(token, expireAt);
                log.info("用户注销成功：userId={}, username={}", claims.getSubject(), claims.get("username"));
            } catch (Exception e) {
                log.warn("注销时解析 Token 失败：{}", e.getMessage());
            }
        }
        return Result.success();
    }

    /**
     * 获取当前登录用户信息（需登录）
     */
    @GetMapping("/info")
    public Result<UserVO> info() {
        return Result.success(userService.getCurrentUser());
    }

    /**
     * 管理员专属接口示例：验证 role=1 权限生效
     */
    @GetMapping("/admin-only")
    @RequireRole(1)
    public Result<String> adminOnly() {
        return Result.success("该接口仅管理员可访问");
    }
}
