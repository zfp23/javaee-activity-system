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

    /** 排序字段（白名单：createTime / startTime / signupCount / capacity / title） */
    private String orderBy;

    /** 排序方向：asc=升序，desc=降序（默认） */
    private String orderDir;
}
