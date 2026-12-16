package com.pxxy.activity.controller;

import com.pxxy.activity.annotation.RequireRole;
import com.pxxy.activity.common.PageResult;
import com.pxxy.activity.common.Result;
import com.pxxy.activity.service.SignupService;
import com.pxxy.activity.vo.SignupVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 报名接口
 *
 * @author pxxy
 */
@RestController
@RequestMapping("/api/signup")
public class SignupController {

    @Autowired
    private SignupService signupService;

    /**
     * 报名活动（登录用户）
     */
    @PostMapping("/{activityId}")
    public Result<Void> signup(@PathVariable Long activityId) {
        signupService.signup(activityId);
        return Result.success();
    }

    /**
     * 取消报名（登录用户，仅本人）
     */
    @PostMapping("/cancel/{signupId}")
    public Result<Void> cancel(@PathVariable Long signupId) {
        signupService.cancel(signupId);
        return Result.success();
    }

    /**
     * 我的报名列表（登录用户）
     */
    @GetMapping("/my")
    public Result<List<SignupVO>> mySignup() {
        return Result.success(signupService.mySignup());
    }

    /**
     * 管理员分页查询报名
     */
    @GetMapping("/list")
    @RequireRole(1)
    public Result<PageResult<SignupVO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        return Result.success(signupService.list(pageNum, pageSize, activityId, userId, status));
    }

    /**
     * 管理员审核报名（通过/拒绝）
     */
    @PutMapping("/review/{signupId}")
    @RequireRole(1)
    public Result<Void> review(@PathVariable Long signupId, @RequestParam Integer status) {
        signupService.review(signupId, status);
        return Result.success();
    }

    /**
     * 查询某活动所有报名（管理员，供导出）
     */
    @GetMapping("/activity/{activityId}")
    @RequireRole(1)
    public Result<List<SignupVO>> listByActivityId(@PathVariable Long activityId) {
        return Result.success(signupService.listByActivityId(activityId));
    }
}
