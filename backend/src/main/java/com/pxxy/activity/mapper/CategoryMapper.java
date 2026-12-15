package com.pxxy.activity.mapper;

import com.pxxy.activity.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 分类 Mapper
 *
 * @author pxxy
 */
@Mapper
public interface CategoryMapper {

    /** 分页查询分类（可按名称模糊搜索） */
    List<Category> list(@Param("name") String name);

    /** 查询全部分类（供下拉框使用） */
    List<Category> listAll();

    /** 根据 ID 查询 */
    Category findById(@Param("id") Long id);

    /** 新增分类 */
    int insert(Category category);

    /** 更新分类 */
    int update(Category category);

    /** 删除分类 */
    int deleteById(@Param("id") Long id);

    /** 检查分类名称是否存在 */
    int countByName(@Param("name") String name);

    /** 检查分类下是否有活动 */
    int countActivityByCategoryId(@Param("categoryId") Long categoryId);
}
