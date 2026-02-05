package com.mall.order.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.order.entity.OrderAddress;
import com.mall.order.mapper.OrderAddressMapper;
import com.mall.order.service.IOrderAddressService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 订单收货地址快照表 服务实现类
 * </p>
 *
 * @author amd
 * @since 2025-10-29
 */
@Service
public class OrderAddressServiceImpl extends ServiceImpl<OrderAddressMapper, OrderAddress> implements IOrderAddressService {

}
