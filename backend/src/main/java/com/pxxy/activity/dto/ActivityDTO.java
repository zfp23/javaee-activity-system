package com.pxxy.activity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动新增/编辑请求 DTO
 *
 * @author pxxy
 */
@Data
public class ActivityDTO {

    /** 活动ID（编辑时必填） */
    private Long id;

    @NotBlank(message = "活动标题不能为空")
    @Size(max = 100, message = "标题长度不能超过 100")
    private String title;

    @NotNull(message = "所属分类不能为空")
    private Long categoryId;

    /** 封面海报图片路径 */
    private String cover;

    @NotBlank(message = "活动地点不能为空")
    private String location;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    @NotNull(message = "报名截止时间不能为空")
    private LocalDateTime signupDeadline;

    @NotNull(message = "报名人数上限不能为空")
    private Integer capacity;

    /** 状态：0=下架 1=上架 */
    private Integer status;

    /** 活动详情描述 */
    private String description;
}
