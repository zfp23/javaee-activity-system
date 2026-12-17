package com.pxxy.activity.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 签到实体
 *
 * @author pxxy
 */
@Data
public class Checkin {

    /** 签到ID */
    private Long id;

    /** 报名记录ID */
    private Long signupId;

    /** 活动ID */
    private Long activityId;

    /** 用户ID */
    private Long userId;

    /** 签到码 */
    private String code;

    /** 签到时间 */
    private LocalDateTime createTime;
}
