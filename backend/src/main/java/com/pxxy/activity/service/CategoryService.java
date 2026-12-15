package com.pxxy.activity.service;

import com.pxxy.activity.common.PageResult;
import com.pxxy.activity.entity.Category;

import java.util.List;

/**
 * 分类服务接口
 *
 * @author pxxy
 */
public interface CategoryService {

    /** 分页查询分类 */
    PageResult<Category> list(int pageNum, int pageSize, String name);

    /** 查询全部分类 */
    List<Category> listAll();

    /** 新增分类 */
    void add(Category category);

    /** 更新分类 */
    void update(Category category);

    /** 删除分类 */
    void delete(Long id);
}
