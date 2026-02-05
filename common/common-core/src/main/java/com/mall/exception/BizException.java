package com.mall.exception;

import lombok.Getter;
import lombok.Setter;

/**
 * 通用业务异常
 */
@Getter
@Setter
public class BizException extends RuntimeException {

    private Integer code;

    public BizException(String msg) {
        super(msg);
        this.code = 400;
    }

}
