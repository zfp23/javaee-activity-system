package com.pxxy.activity.service.impl;

import com.alibaba.excel.EasyExcel;
import com.pxxy.activity.common.ResultCode;
import com.pxxy.activity.entity.Activity;
import com.pxxy.activity.entity.Checkin;
import com.pxxy.activity.entity.Signup;
import com.pxxy.activity.excel.CheckinExportVO;
import com.pxxy.activity.exception.BusinessException;
import com.pxxy.activity.mapper.ActivityMapper;
import com.pxxy.activity.mapper.CheckinMapper;
import com.pxxy.activity.mapper.SignupMapper;
import com.pxxy.activity.service.CheckinService;
import com.pxxy.activity.util.UserContext;
import com.pxxy.activity.vo.CheckinVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 签到服务实现
 *
 * @author pxxy
 */
@Service
public class CheckinServiceImpl implements CheckinService {

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private SignupMapper signupMapper;

    @Autowired
    private CheckinMapper checkinMapper;

    private final SecureRandom random = new SecureRandom();

    @Override
    public String refreshSignupCode(Long activityId) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        String code = String.format("%06d", random.nextInt(1000000));
        activityMapper.updateSignupCode(activityId, code);
        return code;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkin(Long activityId, String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new BusinessException(ResultCode.CHECKIN_CODE_ERROR);
        }
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        // 校验签到码
        if (activity.getSignupCode() == null || !activity.getSignupCode().equals(code.trim())) {
            throw new BusinessException(ResultCode.CHECKIN_CODE_ERROR);
        }
        Long userId = UserContext.getUserId();
        // 校验是否已报名（且报名已通过）
        Signup signup = signupMapper.findByActivityAndUser(activityId, userId);
        if (signup == null || signup.getStatus() == null || signup.getStatus() != 1) {
            throw new BusinessException(ResultCode.CHECKIN_NO_SIGNUP);
        }
        // 校验是否已签到
        Checkin exist = checkinMapper.findBySignupId(signup.getId());
        if (exist != null) {
            throw new BusinessException(ResultCode.CHECKIN_EXISTS);
        }
        // 写入签到记录
        Checkin checkin = new Checkin();
        checkin.setSignupId(signup.getId());
        checkin.setActivityId(activityId);
        checkin.setUserId(userId);
        checkin.setCode(code.trim());
        checkinMapper.insert(checkin);
    }

    @Override
    public List<CheckinVO> listByActivity(Long activityId) {
        return checkinMapper.listByActivityId(activityId);
    }

    @Override
    public List<CheckinVO> listMy() {
        return checkinMapper.listByUserId(UserContext.getUserId());
    }

    @Override
    public void exportCheckinExcel(Long activityId, HttpServletResponse response) {
        List<CheckinVO> checkins = checkinMapper.listByActivityId(activityId);
        List<CheckinExportVO> exportList = new ArrayList<>();
        int index = 1;
        for (CheckinVO c : checkins) {
            CheckinExportVO vo = new CheckinExportVO();
            vo.setIndex(index++);
            vo.setActivityTitle(c.getActivityTitle());
            vo.setActivityLocation(c.getActivityLocation());
            vo.setUsername(c.getUsername());
            vo.setNickname(c.getNickname());
            vo.setCreateTime(c.getCreateTime() == null ? "" : c.getCreateTime().format(DATETIME_FORMATTER));
            exportList.add(vo);
        }
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("签到记录_" + activityId, StandardCharsets.UTF_8)
                    .replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), CheckinExportVO.class)
                    .sheet("签到记录")
                    .doWrite(exportList);
        } catch (IOException e) {
            throw new BusinessException(ResultCode.ERROR.getCode(), "导出失败：" + e.getMessage());
        }
    }
}
