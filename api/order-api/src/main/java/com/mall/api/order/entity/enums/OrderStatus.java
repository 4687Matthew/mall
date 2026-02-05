package com.mall.api.order.entity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.EnumSet;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@AllArgsConstructor
@Getter
public enum OrderStatus {

    ALL         ((byte) 0, "全部订单"),
    WAIT_PAYMENT((byte) 1, "待付款"),
    WAIT_DELIVER((byte) 2, "待发货"),
    WAIT_RECEIVE((byte) 3, "待收货"),
    WAIT_COMMENT((byte) 4, "待评价"),
    FINISHED    ((byte) 5, "已完成"),
    CANCELLED   ((byte) 6, "已取消");

    private final Byte code;
    private final String desc;

    /* ==================== 工具方法 ==================== */

    private static final Map<Byte, OrderStatus> CACHE = EnumSet.allOf(OrderStatus.class)
            .stream()
            .collect(Collectors.toMap(OrderStatus::getCode, Function.identity()));

    /** Byte -> Enum */
    public static OrderStatus of(Byte code) {
        return CACHE.get(code);
    }

    /** 直接取描述，避免空指针 */
    public static String getDesc(Byte code) {
        OrderStatus status = of(code);
        return status == null ? "" : status.getDesc();
    }

    /** 是否为终态 */
    public boolean isFinal() {
        return this == FINISHED || this == CANCELLED;
    }

    /** 是否已支付（>待付款 且 未取消） */
    public boolean hasPaid() {
        return this != WAIT_PAYMENT && this != CANCELLED;
    }
}
