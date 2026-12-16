package com.pxxy.activity.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一响应状态码枚举
 *
 * @author pxxy
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    ERROR(500, "服务器内部错误"),

    // 业务错误码
    USERNAME_EXISTS(1001, "用户名已存在"),
    USERNAME_OR_PASSWORD_ERROR(1002, "用户名或密码错误"),
    ACCOUNT_DISABLED(1003, "账号已被禁用"),
    ACTIVITY_NOT_FOUND(2001, "活动不存在"),
    ACTIVITY_NOT_ONLINE(2006, "活动未上架，无法报名"),
    ACTIVITY_FULL(2002, "活动报名人数已满"),
    SIGNUP_EXISTS(2003, "您已报名该活动，请勿重复报名"),
    SIGNUP_CLOSED(2004, "活动报名已截止"),
    SIGNUP_NOT_FOUND(2005, "报名记录不存在"),
    CHECKIN_CODE_ERROR(3001, "签到码错误"),
    CHECKIN_EXISTS(3002, "您已签到，请勿重复签到"),
    CHECKIN_NO_SIGNUP(3003, "您尚未报名该活动，无法签到"),
    FILE_UPLOAD_ERROR(4001, "文件上传失败"),
    FILE_NOT_FOUND(4002, "文件不存在"),
    FILE_TYPE_NOT_ALLOWED(4003, "文件类型不允许");

    /** 状态码 */
    private final int code;
    /** 提示信息 */
    private final String message;
}
