package com.mall.seckill.vo;

import com.mall.money.Money;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class OrderSummary {
    private Integer goodsCount;        // 总件数
    @Money
    private Long totalPrice;        // 商品总价
    @Money
    private Long postFee;            // 运费
    @Money
    private Long totalPayPrice;    // 应付总额
}
