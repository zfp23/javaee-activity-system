package com.pxxy.activity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报名视图对象（含关联的活动、用户信息）
 *
 * @author pxxy
 */
@Data
public class SignupVO {

    /** 报名ID */
    private Long id;

    /** 活动ID */
    private Long activityId;

    /** 活动标题（关联 activity） */
    private String activityTitle;

    /** 活动地点（关联 activity） */
    private String activityLocation;

    /** 活动开始时间（关联 activity） */
    private LocalDateTime activityStartTime;

    /** 分类名称（关联 category） */
    private String categoryName;

    /** 用户ID */
    private Long userId;

    /** 用户昵称（关联 user） */
    private String nickname;

    /** 用户名 */
    private String username;

    /** 状态：0=待审核 1=已通过 2=已取消 3=已拒绝 */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 报名时间 */
    private LocalDateTime createTime;
}
