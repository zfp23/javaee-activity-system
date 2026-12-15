package com.pxxy.activity.service;

import com.pxxy.activity.common.PageResult;
import com.pxxy.activity.entity.Location;

import java.util.List;

/**
 * 地点服务接口
 *
 * @author pxxy
 */
public interface LocationService {

    /** 分页查询地点 */
    PageResult<Location> list(int pageNum, int pageSize, String name);

    /** 查询全部地点 */
    List<Location> listAll();

    /** 新增地点 */
    void add(Location location);

    /** 更新地点 */
    void update(Location location);

    /** 删除地点 */
    void delete(Long id);
}
