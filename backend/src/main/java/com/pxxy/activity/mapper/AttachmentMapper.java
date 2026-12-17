package com.pxxy.activity.mapper;

import com.pxxy.activity.entity.Attachment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 活动附件 Mapper
 *
 * @author pxxy
 */
@Mapper
public interface AttachmentMapper {

    /** 查询某活动的所有附件 */
    List<Attachment> listByActivityId(@Param("activityId") Long activityId);

    /** 根据 ID 查询附件 */
    Attachment findById(@Param("id") Long id);

    /** 新增附件 */
    int insert(Attachment attachment);

    /** 删除附件 */
    int deleteById(@Param("id") Long id);
}
