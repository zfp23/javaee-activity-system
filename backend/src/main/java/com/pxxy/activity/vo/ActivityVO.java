package com.pxxy.activity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动视图对象（含关联的分类名、发布人昵称）
 *
 * @author pxxy
 */
@Data
public class ActivityVO {

    /** 活动ID */
    private Long id;

    /** 活动标题 */
    private String title;

    /** 分类ID */
    private Long categoryId;

    /** 分类名称（关联 category 表） */
    private String categoryName;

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

    /** 发布人ID */
    private Long createUser;

    /** 发布人昵称（关联 user 表） */
    private String creatorName;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
