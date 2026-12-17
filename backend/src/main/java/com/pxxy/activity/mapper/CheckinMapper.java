package com.pxxy.activity.mapper;

import com.pxxy.activity.entity.Checkin;
import com.pxxy.activity.vo.CheckinVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 签到 Mapper
 *
 * @author pxxy
 */
@Mapper
public interface CheckinMapper {

    /** 查询某活动的签到记录（含用户信息，供管理员查看/导出） */
    List<CheckinVO> listByActivityId(@Param("activityId") Long activityId);

    /** 查询某用户的签到记录（学生视角） */
    List<CheckinVO> listByUserId(@Param("userId") Long userId);

    /** 根据报名记录ID查询签到（防重复签到） */
    Checkin findBySignupId(@Param("signupId") Long signupId);

    /** 新增签到 */
    int insert(Checkin checkin);

    /** 统计某活动已签到人数 */
    int countByActivityId(@Param("activityId") Long activityId);
}
