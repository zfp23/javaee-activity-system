package com.pxxy.activity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 签到视图对象（含关联活动、用户信息）
 *
 * @author pxxy
 */
@Data
public class CheckinVO {

    /** 签到ID */
    private Long id;

    /** 活动ID */
    private Long activityId;

    /** 活动标题（关联 activity） */
    private String activityTitle;

    /** 活动地点（关联 activity） */
    private String activityLocation;

    /** 用户ID */
    private Long userId;

    /** 用户昵称（关联 user） */
    private String nickname;

    /** 用户名 */
    private String username;

    /** 签到码 */
    private String code;

    /** 签到时间 */
    private LocalDateTime createTime;
}
