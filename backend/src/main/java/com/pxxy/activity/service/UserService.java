package com.pxxy.activity.service;

import com.pxxy.activity.dto.LoginDTO;
import com.pxxy.activity.dto.RegisterDTO;
import com.pxxy.activity.vo.LoginVO;
import com.pxxy.activity.vo.UserVO;

/**
 * 用户服务接口
 *
 * @author pxxy
 */
public interface UserService {

    /**
     * 用户注册
     */
    void register(RegisterDTO dto);

    /**
     * 用户登录
     */
    LoginVO login(LoginDTO dto);

    /**
     * 获取当前登录用户信息
     */
    UserVO getCurrentUser();
}
