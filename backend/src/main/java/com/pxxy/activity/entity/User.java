package com.pxxy.activity.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体
 *
 * @author pxxy
 */
@Data
public class User {

    /** 用户ID */
    private Long id;

    /** 用户名（登录账号） */
    private String username;

    /** 密码（BCrypt 加密，序列化时忽略） */
    @JsonIgnore
    private String password;

    /** 昵称 */
    private String nickname;

    /** 角色：0=普通用户 1=管理员 */
    private Integer role;

    /** 头像文件路径 */
    private String avatar;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 状态：0=禁用 1=正常 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
