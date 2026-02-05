package com.mall.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.api.order.entity.OrderRefund;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author amd
 * @since 2025-11-20
 */
public interface IOrderRefundService extends IService<OrderRefund> {

    String creatRefund(String orderId);

    void updateRefundStatus(OrderRefund dto);
}
