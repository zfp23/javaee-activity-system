package com.pxxy.activity.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pxxy.activity.common.PageResult;
import com.pxxy.activity.common.ResultCode;
import com.pxxy.activity.dto.ActivityDTO;
import com.pxxy.activity.dto.ActivityQueryDTO;
import com.pxxy.activity.entity.Activity;
import com.pxxy.activity.exception.BusinessException;
import com.pxxy.activity.mapper.ActivityMapper;
import com.pxxy.activity.service.ActivityService;
import com.pxxy.activity.util.UserContext;
import com.pxxy.activity.vo.ActivityVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.List;

/**
 * 活动服务实现
 *
 * @author pxxy
 */
@Slf4j
@Service
public class ActivityServiceImpl implements ActivityService {

    @Autowired
    private ActivityMapper activityMapper;

    private final SecureRandom random = new SecureRandom();

    @Override
    public PageResult<ActivityVO> list(int pageNum, int pageSize, ActivityQueryDTO query) {
        PageHelper.startPage(pageNum, pageSize);
        List<ActivityVO> list = activityMapper.list(query);
        return PageResult.of(new PageInfo<>(list));
    }

    @Override
    public ActivityVO detail(Long id) {
        ActivityVO vo = activityMapper.findDetailById(id);
        if (vo == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        return vo;
    }

    @Override
    public void add(ActivityDTO dto) {
        validateTime(dto);
        Activity activity = new Activity();
        activity.setTitle(dto.getTitle());
        activity.setCategoryId(dto.getCategoryId());
        activity.setCover(dto.getCover());
        activity.setLocation(dto.getLocation());
        activity.setStartTime(dto.getStartTime());
        activity.setEndTime(dto.getEndTime());
        activity.setSignupDeadline(dto.getSignupDeadline());
        activity.setCapacity(dto.getCapacity());
        activity.setStatus(dto.getStatus() == null ? 0 : dto.getStatus());
        activity.setDescription(dto.getDescription());
        activity.setSignupCode(generateSignupCode());
        activity.setCreateUser(UserContext.getUserId());
        activityMapper.insert(activity);
        log.info("新增活动成功：id={}, title={}, operator={}", activity.getId(), activity.getTitle(), UserContext.getUserId());
    }

    @Override
    public void update(ActivityDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "活动ID不能为空");
        }
        if (activityMapper.findById(dto.getId()) == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        if (dto.getStartTime() != null && dto.getEndTime() != null) {
            validateTime(dto);
        }
        Activity activity = new Activity();
        activity.setId(dto.getId());
        activity.setTitle(dto.getTitle());
        activity.setCategoryId(dto.getCategoryId());
        activity.setCover(dto.getCover());
        activity.setLocation(dto.getLocation());
        activity.setStartTime(dto.getStartTime());
        activity.setEndTime(dto.getEndTime());
        activity.setSignupDeadline(dto.getSignupDeadline());
        activity.setCapacity(dto.getCapacity());
        activity.setStatus(dto.getStatus());
        activity.setDescription(dto.getDescription());
        activityMapper.update(activity);
        log.info("更新活动成功：id={}", activity.getId());
    }

    @Override
    public void delete(Long id) {
        if (activityMapper.findById(id) == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        activityMapper.deleteById(id);
        log.info("删除活动成功：id={}", id);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "状态值不合法");
        }
        if (activityMapper.findById(id) == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        Activity activity = new Activity();
        activity.setId(id);
        activity.setStatus(status);
        activityMapper.update(activity);
    }

    /** 校验时间合理性 */
    private void validateTime(ActivityDTO dto) {
        if (dto.getEndTime().isBefore(dto.getStartTime())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "结束时间不能早于开始时间");
        }
        if (dto.getSignupDeadline().isAfter(dto.getStartTime())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "报名截止时间不能晚于活动开始时间");
        }
    }

    /** 生成 6 位数字签到码 */
    private String generateSignupCode() {
        return String.format("%06d", random.nextInt(1000000));
    }
}
