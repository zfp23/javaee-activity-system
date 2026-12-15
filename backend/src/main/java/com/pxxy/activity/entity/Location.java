package com.pxxy.activity.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动地点实体
 *
 * @author pxxy
 */
@Data
public class Location {

    /** 地点ID */
    private Long id;

    /** 地点名称 */
    private String name;

    /** 所在楼栋 */
    private String building;

    /** 可容纳人数 */
    private Integer capacity;

    /** 地点描述 */
    private String description;

    /** 创建时间 */
    private LocalDateTime createTime;
}
