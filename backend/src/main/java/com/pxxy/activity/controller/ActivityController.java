package com.pxxy.activity.controller;

import com.pxxy.activity.annotation.RequireRole;
import com.pxxy.activity.common.PageResult;
import com.pxxy.activity.common.Result;
import com.pxxy.activity.dto.ActivityDTO;
import com.pxxy.activity.dto.ActivityQueryDTO;
import com.pxxy.activity.service.ActivityService;
import com.pxxy.activity.vo.ActivityVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 活动接口
 *
 * @author pxxy
 */
@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    /**
     * 分页查询活动（登录用户均可访问，支持关键词/分类/状态筛选）
     */
    @GetMapping("/list")
    public Result<PageResult<ActivityVO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String orderBy,
            @RequestParam(required = false) String orderDir) {
        ActivityQueryDTO query = new ActivityQueryDTO();
        query.setKeyword(keyword);
        query.setCategoryId(categoryId);
        query.setStatus(status);
        query.setOrderBy(orderBy);
        query.setOrderDir(orderDir);
        return Result.success(activityService.list(pageNum, pageSize, query));
    }

    /**
     * 查询活动详情
     */
    @GetMapping("/{id}")
    public Result<ActivityVO> detail(@PathVariable Long id) {
        return Result.success(activityService.detail(id));
    }

    /**
     * 新增活动（仅管理员）
     */
    @PostMapping
    @RequireRole(1)
    public Result<Void> add(@Valid @RequestBody ActivityDTO dto) {
        activityService.add(dto);
        return Result.success();
    }

    /**
     * 更新活动（仅管理员）
     */
    @PutMapping
    @RequireRole(1)
    public Result<Void> update(@Valid @RequestBody ActivityDTO dto) {
        activityService.update(dto);
        return Result.success();
    }

    /**
     * 删除活动（仅管理员）
     */
    @DeleteMapping("/{id}")
    @RequireRole(1)
    public Result<Void> delete(@PathVariable Long id) {
        activityService.delete(id);
        return Result.success();
    }

    /**
     * 上架/下架活动（仅管理员）
     */
    @PutMapping("/{id}/status")
    @RequireRole(1)
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        activityService.changeStatus(id, status);
        return Result.success();
    }
}
