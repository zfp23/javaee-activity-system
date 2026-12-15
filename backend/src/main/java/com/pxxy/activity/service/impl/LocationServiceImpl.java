package com.pxxy.activity.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pxxy.activity.common.PageResult;
import com.pxxy.activity.common.ResultCode;
import com.pxxy.activity.entity.Location;
import com.pxxy.activity.exception.BusinessException;
import com.pxxy.activity.mapper.LocationMapper;
import com.pxxy.activity.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 地点服务实现
 *
 * @author pxxy
 */
@Service
public class LocationServiceImpl implements LocationService {

    @Autowired
    private LocationMapper locationMapper;

    @Override
    public PageResult<Location> list(int pageNum, int pageSize, String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<Location> list = locationMapper.list(name);
        return PageResult.of(new PageInfo<>(list));
    }

    @Override
    public List<Location> listAll() {
        return locationMapper.listAll();
    }

    @Override
    public void add(Location location) {
        if (locationMapper.countByName(location.getName()) > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "地点名称已存在");
        }
        locationMapper.insert(location);
    }

    @Override
    public void update(Location location) {
        Location exist = locationMapper.findById(location.getId());
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        if (location.getName() != null && !location.getName().equals(exist.getName())
                && locationMapper.countByName(location.getName()) > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "地点名称已存在");
        }
        locationMapper.update(location);
    }

    @Override
    public void delete(Long id) {
        if (locationMapper.findById(id) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        locationMapper.deleteById(id);
    }
}
