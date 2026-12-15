package com.pxxy.activity.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pxxy.activity.common.PageResult;
import com.pxxy.activity.common.ResultCode;
import com.pxxy.activity.entity.Category;
import com.pxxy.activity.exception.BusinessException;
import com.pxxy.activity.mapper.CategoryMapper;
import com.pxxy.activity.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类服务实现
 *
 * @author pxxy
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public PageResult<Category> list(int pageNum, int pageSize, String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<Category> list = categoryMapper.list(name);
        return PageResult.of(new PageInfo<>(list));
    }

    @Override
    public List<Category> listAll() {
        return categoryMapper.listAll();
    }

    @Override
    public void add(Category category) {
        if (categoryMapper.countByName(category.getName()) > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "分类名称已存在");
        }
        if (category.getSort() == null) {
            category.setSort(0);
        }
        categoryMapper.insert(category);
    }

    @Override
    public void update(Category category) {
        Category exist = categoryMapper.findById(category.getId());
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        // 若改名，检查新名称是否与其他分类冲突
        if (category.getName() != null && !category.getName().equals(exist.getName())
                && categoryMapper.countByName(category.getName()) > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "分类名称已存在");
        }
        categoryMapper.update(category);
    }

    @Override
    public void delete(Long id) {
        if (categoryMapper.findById(id) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        if (categoryMapper.countActivityByCategoryId(id) > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该分类下存在活动，无法删除");
        }
        categoryMapper.deleteById(id);
    }
}
