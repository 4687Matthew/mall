package com.mall.api.order.entity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RefundStatus {

    APPLYING(0, "申请退款中"),
    SUCCESS(1, "退款成功"),
    FAIL(2, "退款失败");

    private final Integer code;
    private final String desc;

    /**
     * 根据 code 获取枚举
     */
    public static RefundStatus of(Integer code) {
        for (RefundStatus value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
