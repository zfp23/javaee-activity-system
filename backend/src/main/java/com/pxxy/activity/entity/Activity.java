package com.pxxy.activity.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动实体
 *
 * @author pxxy
 */
@Data
public class Activity {

    /** 活动ID */
    private Long id;

    /** 活动标题 */
    private String title;

    /** 所属分类ID */
    private Long categoryId;

    /** 封面海报图片路径 */
    private String cover;

    /** 活动地点 */
    private String location;

    /** 开始时间 */
    private LocalDateTime startTime;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 报名截止时间 */
    private LocalDateTime signupDeadline;

    /** 报名人数上限 */
    private Integer capacity;

    /** 已报名人数 */
    private Integer signupCount;

    /** 签到码 */
    private String signupCode;

    /** 状态：0=下架 1=上架 */
    private Integer status;

    /** 活动详情描述 */
    private String description;

    /** 发布人（管理员）ID */
    private Long createUser;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
