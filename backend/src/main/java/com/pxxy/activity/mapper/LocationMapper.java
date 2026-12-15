package com.pxxy.activity.mapper;

import com.pxxy.activity.entity.Location;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 地点 Mapper
 *
 * @author pxxy
 */
@Mapper
public interface LocationMapper {

    /** 分页查询地点（可按名称/楼栋模糊搜索） */
    List<Location> list(@Param("name") String name);

    /** 查询全部地点（供下拉框使用） */
    List<Location> listAll();

    /** 根据 ID 查询 */
    Location findById(@Param("id") Long id);

    /** 新增地点 */
    int insert(Location location);

    /** 更新地点 */
    int update(Location location);

    /** 删除地点 */
    int deleteById(@Param("id") Long id);

    /** 检查地点名称是否存在 */
    int countByName(@Param("name") String name);
}
