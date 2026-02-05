package com.mall.order.dto;

import com.mall.api.cart.model.Sku;
import com.mall.money.Money;
import com.mall.order.entity.OrderAddress;
import lombok.Data;

import java.util.List;

@Data
public class submitOrderDto {

    private OrderAddress address;
    private Byte payType;
    @Money
    private Long totalAmount;
    // 商品信息，获取订单信息后设置
    private List<Sku> goods;

}
