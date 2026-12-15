package com.pxxy.activity.controller;

import com.pxxy.activity.annotation.RequireRole;
import com.pxxy.activity.common.PageResult;
import com.pxxy.activity.common.Result;
import com.pxxy.activity.entity.Location;
import com.pxxy.activity.service.LocationService;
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

import java.util.List;

/**
 * 地点接口
 *
 * @author pxxy
 */
@RestController
@RequestMapping("/api/location")
public class LocationController {

    @Autowired
    private LocationService locationService;

    /**
     * 分页查询地点（登录用户均可访问）
     */
    @GetMapping("/list")
    public Result<PageResult<Location>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name) {
        return Result.success(locationService.list(pageNum, pageSize, name));
    }

    /**
     * 查询全部地点（供下拉框使用）
     */
    @GetMapping("/all")
    public Result<List<Location>> listAll() {
        return Result.success(locationService.listAll());
    }

    /**
     * 新增地点（仅管理员）
     */
    @PostMapping
    @RequireRole(1)
    public Result<Void> add(@RequestBody Location location) {
        locationService.add(location);
        return Result.success();
    }

    /**
     * 更新地点（仅管理员）
     */
    @PutMapping
    @RequireRole(1)
    public Result<Void> update(@RequestBody Location location) {
        locationService.update(location);
        return Result.success();
    }

    /**
     * 删除地点（仅管理员）
     */
    @DeleteMapping("/{id}")
    @RequireRole(1)
    public Result<Void> delete(@PathVariable Long id) {
        locationService.delete(id);
        return Result.success();
    }
}
