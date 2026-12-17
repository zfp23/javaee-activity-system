package com.pxxy.activity.controller;

import com.pxxy.activity.annotation.RequireRole;
import com.pxxy.activity.common.Result;
import com.pxxy.activity.service.CheckinService;
import com.pxxy.activity.vo.CheckinVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 签到接口
 *
 * @author pxxy
 */
@RestController
@RequestMapping("/api/checkin")
public class CheckinController {

    @Autowired
    private CheckinService checkinService;

    /**
     * 刷新签到码（仅管理员）
     */
    @PostMapping("/refresh-code/{activityId}")
    @RequireRole(1)
    public Result<Map<String, String>> refreshCode(@PathVariable Long activityId) {
        String code = checkinService.refreshSignupCode(activityId);
        return Result.success(Map.of("signupCode", code));
    }

    /**
     * 学生签到（输入签到码）
     */
    @PostMapping("/{activityId}")
    public Result<Void> checkin(@PathVariable Long activityId, @RequestParam String code) {
        checkinService.checkin(activityId, code);
        return Result.success();
    }

    /**
     * 查询某活动的签到记录（仅管理员）
     */
    @GetMapping("/activity/{activityId}")
    @RequireRole(1)
    public Result<List<CheckinVO>> listByActivity(@PathVariable Long activityId) {
        return Result.success(checkinService.listByActivity(activityId));
    }

    /**
     * 查询我的签到记录
     */
    @GetMapping("/my")
    public Result<List<CheckinVO>> listMy() {
        return Result.success(checkinService.listMy());
    }

    /**
     * 导出某活动签到记录 Excel（仅管理员）
     */
    @GetMapping("/export/{activityId}")
    @RequireRole(1)
    public void exportCheckin(@PathVariable Long activityId, HttpServletResponse response) {
        checkinService.exportCheckinExcel(activityId, response);
    }
}
