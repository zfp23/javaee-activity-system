package com.pxxy.activity.service;

import com.pxxy.activity.common.PageResult;
import com.pxxy.activity.vo.SignupVO;

import java.util.List;

/**
 * 报名服务接口
 *
 * @author pxxy
 */
public interface SignupService {

    /** 用户报名活动 */
    void signup(Long activityId);

    /** 用户取消报名 */
    void cancel(Long signupId);

    /** 查询我的报名列表 */
    List<SignupVO> mySignup();

    /** 管理员分页查询报名（可按活动/用户/状态筛选） */
    PageResult<SignupVO> list(int pageNum, int pageSize, Long activityId, Long userId, Integer status);

    /** 管理员审核报名（通过/拒绝） */
    void review(Long signupId, Integer status);

    /** 查询某活动所有报名（供导出） */
    List<SignupVO> listByActivityId(Long activityId);
}
