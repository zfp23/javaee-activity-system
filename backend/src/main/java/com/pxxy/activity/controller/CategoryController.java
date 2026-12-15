package com.pxxy.activity.controller;

import com.pxxy.activity.annotation.RequireRole;
import com.pxxy.activity.common.PageResult;
import com.pxxy.activity.common.Result;
import com.pxxy.activity.entity.Category;
import com.pxxy.activity.service.CategoryService;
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
 * 分类接口
 *
 * @author pxxy
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 分页查询分类（登录用户均可访问）
     */
    @GetMapping("/list")
    public Result<PageResult<Category>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name) {
        return Result.success(categoryService.list(pageNum, pageSize, name));
    }

    /**
     * 查询全部分类（供下拉框使用）
     */
    @GetMapping("/all")
    public Result<List<Category>> listAll() {
        return Result.success(categoryService.listAll());
    }

    /**
     * 新增分类（仅管理员）
     */
    @PostMapping
    @RequireRole(1)
    public Result<Void> add(@RequestBody Category category) {
        categoryService.add(category);
        return Result.success();
    }

    /**
     * 更新分类（仅管理员）
     */
    @PutMapping
    @RequireRole(1)
    public Result<Void> update(@RequestBody Category category) {
        categoryService.update(category);
        return Result.success();
    }

    /**
     * 删除分类（仅管理员）
     */
    @DeleteMapping("/{id}")
    @RequireRole(1)
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }
}
