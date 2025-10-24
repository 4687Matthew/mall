package com.mall.order.service.impl;

import com.mall.order.entity.OrderHeader;
import com.mall.order.mapper.OrderHeaderMapper;
import com.mall.order.service.IOrderHeaderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 订单头表 服务实现类
 * </p>
 *
 * @author amd
 * @since 2025-10-20
 */
@Service
public class OrderHeaderServiceImpl extends ServiceImpl<OrderHeaderMapper, OrderHeader> implements IOrderHeaderService {

}
