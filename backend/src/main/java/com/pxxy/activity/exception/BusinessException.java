package com.pxxy.activity.exception;

import com.pxxy.activity.common.ResultCode;
import lombok.Getter;

/**
 * 业务异常
 *
 * @author pxxy
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.ERROR.getCode();
    }
}
