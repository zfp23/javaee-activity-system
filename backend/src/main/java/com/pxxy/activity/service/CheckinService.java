package com.pxxy.activity.service;

import com.pxxy.activity.vo.CheckinVO;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

/**
 * 签到服务接口
 *
 * @author pxxy
 */
public interface CheckinService {

    /**
     * 刷新签到码（仅管理员）
     */
    String refreshSignupCode(Long activityId);

    /**
     * 学生签到（输入签到码）
     */
    void checkin(Long activityId, String code);

    /**
     * 查询某活动的签到记录（管理员）
     */
    List<CheckinVO> listByActivity(Long activityId);

    /**
     * 查询我的签到记录（学生）
     */
    List<CheckinVO> listMy();

    /**
     * 导出某活动签到记录 Excel（管理员）
     */
    void exportCheckinExcel(Long activityId, HttpServletResponse response);
}
