package com.pxxy.activity.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pxxy.activity.common.PageResult;
import com.pxxy.activity.common.ResultCode;
import com.pxxy.activity.entity.Activity;
import com.pxxy.activity.entity.Signup;
import com.pxxy.activity.exception.BusinessException;
import com.pxxy.activity.mapper.ActivityMapper;
import com.pxxy.activity.mapper.SignupMapper;
import com.pxxy.activity.service.SignupService;
import com.pxxy.activity.util.UserContext;
import com.pxxy.activity.vo.SignupVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 报名服务实现
 *
 * @author pxxy
 */
@Service
public class SignupServiceImpl implements SignupService {

    @Autowired
    private SignupMapper signupMapper;

    @Autowired
    private ActivityMapper activityMapper;

    /**
     * 报名活动（事务：插入报名记录 + 已报名人数自增，保证原子性）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signup(Long activityId) {
        Long userId = UserContext.getUserId();
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        // 活动必须上架
        if (activity.getStatus() == null || activity.getStatus() != 1) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_ONLINE);
        }
        // 报名截止校验
        if (activity.getSignupDeadline() != null
                && activity.getSignupDeadline().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ResultCode.SIGNUP_CLOSED);
        }
        // 名额校验
        if (activity.getSignupCount() != null && activity.getSignupCount() >= activity.getCapacity()) {
            throw new BusinessException(ResultCode.ACTIVITY_FULL);
        }
        // 重复报名校验
        if (signupMapper.findByActivityAndUser(activityId, userId) != null) {
            throw new BusinessException(ResultCode.SIGNUP_EXISTS);
        }

        Signup signup = new Signup();
        signup.setActivityId(activityId);
        signup.setUserId(userId);
        signup.setStatus(1); // 报名即通过
        signupMapper.insert(signup);

        // 已报名人数 +1
        activityMapper.incrementSignupCount(activityId);
    }

    /**
     * 取消报名（事务：状态改为已取消 + 已报名人数自减）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long signupId) {
        Long userId = UserContext.getUserId();
        Signup signup = signupMapper.findById(signupId);
        if (signup == null) {
            throw new BusinessException(ResultCode.SIGNUP_NOT_FOUND);
        }
        // 只能取消自己的报名
        if (!signup.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (signup.getStatus() != null && signup.getStatus() == 1) {
            signupMapper.updateStatus(signupId, 2);
            // 已报名人数 -1（需避免为负数）
            Activity activity = activityMapper.findById(signup.getActivityId());
            if (activity != null && activity.getSignupCount() != null && activity.getSignupCount() > 0) {
                activityMapper.decrementSignupCount(signup.getActivityId());
            }
        } else {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "当前状态不可取消");
        }
    }

    @Override
    public List<SignupVO> mySignup() {
        return signupMapper.listByUserId(UserContext.getUserId());
    }

    @Override
    public PageResult<SignupVO> list(int pageNum, int pageSize, Long activityId, Long userId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<SignupVO> list = signupMapper.list(activityId, userId, status);
        return PageResult.of(new PageInfo<>(list));
    }

    /**
     * 审核报名（事务：状态更新 + 已报名人数调整）
     * <p>本系统报名默认"已通过"，管理员可"拒绝"已通过的报名（人数 -1）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void review(Long signupId, Integer status) {
        if (status == null || (status != 1 && status != 3)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "审核状态不合法（仅支持 1=通过 3=拒绝）");
        }
        Signup signup = signupMapper.findById(signupId);
        if (signup == null) {
            throw new BusinessException(ResultCode.SIGNUP_NOT_FOUND);
        }
        Integer currentStatus = signup.getStatus();
        // 拒绝：仅"已通过"状态可拒绝
        if (status == 3) {
            if (currentStatus == null || currentStatus != 1) {
                throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该报名当前状态不可拒绝");
            }
            signupMapper.updateStatus(signupId, 3);
            activityMapper.decrementSignupCount(signup.getActivityId());
        } else {
            // 通过：仅"待审核"状态可通过
            if (currentStatus == null || currentStatus != 0) {
                throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该报名当前状态不可通过");
            }
            signupMapper.updateStatus(signupId, 1);
            activityMapper.incrementSignupCount(signup.getActivityId());
        }
    }

    @Override
    public List<SignupVO> listByActivityId(Long activityId) {
        return signupMapper.listByActivityId(activityId);
    }
}
