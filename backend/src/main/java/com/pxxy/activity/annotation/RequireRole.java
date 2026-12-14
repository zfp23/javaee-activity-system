package com.pxxy.activity.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色权限注解
 * <p>
 * 标注在 Controller 方法上，声明访问该接口所需的角色。
 * 默认允许所有已登录用户；指定 role 后仅该角色可访问。
 *
 * @author pxxy
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {

    /**
     * 允许访问的角色：0=普通用户 1=管理员
     * 为空表示任意已登录用户均可访问
     */
    int[] value() default {};
}
