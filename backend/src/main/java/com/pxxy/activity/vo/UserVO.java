package com.pxxy.activity.vo;

import lombok.Data;

/**
 * 登录成功后返回的用户信息 VO（不含密码）
 *
 * @author pxxy
 */
@Data
public class UserVO {

    private Long id;

    private String username;

    private String nickname;

    private Integer role;

    private String avatar;

    private String phone;

    private String email;
}
