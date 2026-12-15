package com.pxxy.activity.dto;

import lombok.Data;

/**
 * 活动查询参数（搜索条件）
 *
 * @author pxxy
 */
@Data
public class ActivityQueryDTO {

    /** 关键词（模糊匹配标题） */
    private String keyword;

    /** 分类ID */
    private Long categoryId;

    /** 状态：0=下架 1=上架，为空查全部 */
    private Integer status;
}
