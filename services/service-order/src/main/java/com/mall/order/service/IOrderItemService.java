package com.mall.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.order.entity.OrderItem;

import java.util.List;

/**
 * <p>
 * 订单项表 服务类
 * </p>
 *
 * @author amd
 * @since 2025-10-20
 */
public interface IOrderItemService extends IService<OrderItem> {

    List<String> getSkuIdByOrderId(String orderId);
}
