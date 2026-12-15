package com.pxxy.activity.service;

import com.pxxy.activity.common.PageResult;
import com.pxxy.activity.dto.ActivityDTO;
import com.pxxy.activity.dto.ActivityQueryDTO;
import com.pxxy.activity.vo.ActivityVO;

/**
 * 活动服务接口
 *
 * @author pxxy
 */
public interface ActivityService {

    /** 分页查询活动 */
    PageResult<ActivityVO> list(int pageNum, int pageSize, ActivityQueryDTO query);

    /** 查询活动详情 */
    ActivityVO detail(Long id);

    /** 新增活动（管理员） */
    void add(ActivityDTO dto);

    /** 更新活动（管理员） */
    void update(ActivityDTO dto);

    /** 删除活动（管理员） */
    void delete(Long id);

    /** 上架/下架活动（管理员） */
    void changeStatus(Long id, Integer status);
}
