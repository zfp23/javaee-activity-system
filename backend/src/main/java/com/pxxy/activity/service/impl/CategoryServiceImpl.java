package com.pxxy.activity.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pxxy.activity.common.PageResult;
import com.pxxy.activity.common.ResultCode;
import com.pxxy.activity.entity.Category;
import com.pxxy.activity.exception.BusinessException;
import com.pxxy.activity.mapper.CategoryMapper;
import com.pxxy.activity.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类服务实现
 * <p>
 * 对「全部分类」热点数据使用 Redis 缓存，减少数据库访问。
 * 增删改时主动失效缓存；Redis 不可用时自动降级为直接查询数据库，不影响业务。
 *
 * @author pxxy
 */
@Slf4j
@Service
public class CategoryServiceImpl implements CategoryService {

    /** 全部分类缓存 key */
    private static final String CATEGORY_ALL_KEY = "campus:category:all";

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public PageResult<Category> list(int pageNum, int pageSize, String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<Category> list = categoryMapper.list(name);
        return PageResult.of(new PageInfo<>(list));
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Category> listAll() {
        // 先查缓存
        try {
            Object cached = redisTemplate.opsForValue().get(CATEGORY_ALL_KEY);
            if (cached instanceof List<?>) {
                return (List<Category>) cached;
            }
        } catch (Exception e) {
            // Redis 不可用（连接失败等），降级为直接查询数据库
            log.warn("Redis 读取分类缓存失败，降级查询数据库：{}", e.getMessage());
        }

        List<Category> list = categoryMapper.listAll();

        // 回写缓存（失败不影响主流程）
        try {
            redisTemplate.opsForValue().set(CATEGORY_ALL_KEY, list);
        } catch (Exception e) {
            log.warn("Redis 写入分类缓存失败：{}", e.getMessage());
        }
        return list;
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
        evictCache();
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
        evictCache();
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
        evictCache();
    }

    /**
     * 主动失效「全部分类」缓存（增删改后调用），失败不影响主流程
     */
    private void evictCache() {
        try {
            redisTemplate.delete(CATEGORY_ALL_KEY);
        } catch (Exception e) {
            log.warn("Redis 删除分类缓存失败：{}", e.getMessage());
        }
    }
}
