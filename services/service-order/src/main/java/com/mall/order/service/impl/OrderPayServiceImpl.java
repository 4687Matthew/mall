package com.mall.order.service.impl;

import com.mall.order.entity.OrderPay;
import com.mall.order.mapper.OrderPayMapper;
import com.mall.order.service.IOrderPayService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 订单支付记录表 服务实现类
 * </p>
 *
 * @author amd
 * @since 2025-10-24
 */
@Service
public class OrderPayServiceImpl extends ServiceImpl<OrderPayMapper, OrderPay> implements IOrderPayService {

}
