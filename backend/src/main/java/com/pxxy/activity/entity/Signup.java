package com.pxxy.activity.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报名实体
 *
 * @author pxxy
 */
@Data
public class Signup {

    /** 报名ID */
    private Long id;

    /** 活动ID */
    private Long activityId;

    /** 报名用户ID */
    private Long userId;

    /** 状态：0=待审核 1=已通过 2=已取消 3=已拒绝 */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 报名时间 */
    private LocalDateTime createTime;
}
