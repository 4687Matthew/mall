package com.mall.order.vo;

import com.fasterxml.jackson.annotation.JsonView;
import com.mall.money.Money;
import com.mall.order.entity.OrderAddress;
import com.mall.order.entity.OrderItem;
import com.mall.order.vo.view.OrderDetailView;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Data
public class OrderDetail {
    @JsonView(OrderDetailView.Simple.class)
    private String id;

    @Money
    @JsonView(OrderDetailView.Simple.class)
    private Long payMoney;

    @Money
    @JsonView(OrderDetailView.Simple.class)
    private Long postFee;

    @JsonView(OrderDetailView.Simple.class)
    private Byte orderState;

    @JsonView(OrderDetailView.Simple.class)
    private LocalDateTime createTime;

    @JsonView(OrderDetailView.WithItems.class)
    private List<OrderItem> skus;

    @JsonView(OrderDetailView.Full.class)
    private OrderSummary summary;

    @JsonView(OrderDetailView.Full.class)
    private OrderAddress orderAddress;
}
