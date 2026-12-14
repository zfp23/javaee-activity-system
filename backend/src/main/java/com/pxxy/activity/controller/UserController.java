package com.pxxy.activity.controller;

import com.pxxy.activity.annotation.RequireRole;
import com.pxxy.activity.common.Result;
import com.pxxy.activity.dto.LoginDTO;
import com.pxxy.activity.dto.RegisterDTO;
import com.pxxy.activity.service.UserService;
import com.pxxy.activity.vo.LoginVO;
import com.pxxy.activity.vo.UserVO;
import jakarta.validation.Valid;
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
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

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
     * 注销（前端删除本地 token 即可，后端无状态，这里仅返回成功）
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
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
