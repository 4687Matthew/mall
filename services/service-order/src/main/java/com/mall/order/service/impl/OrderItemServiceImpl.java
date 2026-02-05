package com.mall.order.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.order.entity.OrderItem;
import com.mall.order.mapper.OrderItemMapper;
import com.mall.order.service.IOrderItemService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 订单项表 服务实现类
 * </p>
 *
 * @author amd
 * @since 2025-10-20
 */
@Service
public class OrderItemServiceImpl extends ServiceImpl<OrderItemMapper, OrderItem> implements IOrderItemService {

    @Override
    public List<String> getSkuIdByOrderId(String orderId) {
        return baseMapper.getSkuIdByOrderId(orderId);
    }
}
