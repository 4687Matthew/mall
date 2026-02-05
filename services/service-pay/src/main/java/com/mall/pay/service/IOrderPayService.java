package com.mall.pay.service;

import com.alipay.api.AlipayApiException;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.mall.pay.entity.OrderPay;

import java.util.Map;

/**
 * <p>
 * 订单支付记录表 服务类
 * </p>
 *
 * @author amd
 * @since 2025-11-03
 */
public interface IOrderPayService extends IService<OrderPay> {

    Boolean test();

    String notifyReq(Map<String, String> params) throws AlipayApiException;

    String pay(String sign) throws JsonProcessingException, AlipayApiException;

    OrderPay findByOrderId(String orderId);
}
