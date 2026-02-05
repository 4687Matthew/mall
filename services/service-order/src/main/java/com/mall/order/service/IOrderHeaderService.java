package com.mall.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.api.common.interfaces.Priceable;
import com.mall.api.order.entity.OrderHeader;
import com.mall.api.order.entity.enums.OrderStatus;
import com.mall.order.dto.submitOrderDto;
import com.mall.order.entity.OrderAddress;
import com.mall.order.entity.OrderItem;
import com.mall.order.vo.OrderResult;
import com.mall.order.vo.OrderSummary;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 订单头表 服务类
 * </p>
 *
 * @author amd
 * @since 2025-10-20
 */
public interface IOrderHeaderService extends IService<OrderHeader> {

    OrderResult creatOrder();

    OrderSummary buildOrderSummary(List<? extends Priceable> skus);

    String submitOrder(submitOrderDto params);

    void updateStatusById(String orderId, OrderStatus orderStatus);

    Map<String, List<OrderItem>> getItemMapByOrderIds(List<String> orderIds);

    OrderAddress getOrderAddress(String id);

    void updateRefundStatus(OrderHeader orderHeader);
}
