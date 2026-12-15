package com.pxxy.activity.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动分类实体
 *
 * @author pxxy
 */
@Data
public class Category {

    /** 分类ID */
    private Long id;

    /** 分类名称 */
    private String name;

    /** 分类描述 */
    private String description;

    /** 排序值（越小越靠前） */
    private Integer sort;

    /** 创建时间 */
    private LocalDateTime createTime;
}
