package com.pxxy.activity.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动附件实体
 *
 * @author pxxy
 */
@Data
public class Attachment {

    /** 附件ID */
    private Long id;

    /** 所属活动ID */
    private Long activityId;

    /** 原始文件名 */
    private String name;

    /** 文件访问路径 */
    private String url;

    /** 文件大小（字节） */
    private Long size;

    /** 上传人ID */
    private Long uploadUser;

    /** 上传时间 */
    private LocalDateTime createTime;
}
