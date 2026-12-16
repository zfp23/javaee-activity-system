package com.pxxy.activity.mapper;

import com.pxxy.activity.entity.Signup;
import com.pxxy.activity.vo.SignupVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 报名 Mapper
 *
 * @author pxxy
 */
@Mapper
public interface SignupMapper {

    /** 分页查询报名（管理员视角，可按活动/用户/状态筛选） */
    List<SignupVO> list(@Param("activityId") Long activityId,
                        @Param("userId") Long userId,
                        @Param("status") Integer status);

    /** 查询我的报名列表（用户视角） */
    List<SignupVO> listByUserId(@Param("userId") Long userId);

    /** 查询某活动下所有报名（含用户信息，供管理员查看/导出） */
    List<SignupVO> listByActivityId(@Param("activityId") Long activityId);

    /** 根据 ID 查询报名 */
    Signup findById(@Param("id") Long id);

    /** 查询用户在指定活动的报名记录 */
    Signup findByActivityAndUser(@Param("activityId") Long activityId, @Param("userId") Long userId);

    /** 新增报名 */
    int insert(Signup signup);

    /** 更新报名状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 统计活动已通过报名数 */
    int countPassedByActivityId(@Param("activityId") Long activityId);
}
