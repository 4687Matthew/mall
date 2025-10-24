package com.mall.order.vo;

import lombok.Data;

@Data
public class OrderSummary {
    private Integer goodsCount;        // 总件数
    private String totalPrice;        // 商品总价
    private String postFee;            // 运费
    private String totalPayPrice;    // 应付总额
}
