package com.pxxy.activity.mapper;

import com.pxxy.activity.dto.ActivityQueryDTO;
import com.pxxy.activity.entity.Activity;
import com.pxxy.activity.vo.ActivityVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 活动 Mapper
 *
 * @author pxxy
 */
@Mapper
public interface ActivityMapper {

    /** 分页查询活动（多表关联 + 动态条件） */
    List<ActivityVO> list(@Param("query") ActivityQueryDTO query);

    /** 根据 ID 查询活动详情（多表关联） */
    ActivityVO findDetailById(@Param("id") Long id);

    /** 根据 ID 查询活动实体 */
    Activity findById(@Param("id") Long id);

    /** 新增活动 */
    int insert(Activity activity);

    /** 更新活动 */
    int update(Activity activity);

    /** 删除活动 */
    int deleteById(@Param("id") Long id);

    /** 更新已报名人数（报名成功 +1） */
    int incrementSignupCount(@Param("id") Long id);

    /** 更新已报名人数（取消/拒绝 -1） */
    int decrementSignupCount(@Param("id") Long id);

    /** 更新活动封面海报 */
    int updateCover(@Param("id") Long id, @Param("cover") String cover);

    /** 刷新签到码 */
    int updateSignupCode(@Param("id") Long id, @Param("signupCode") String signupCode);
}
