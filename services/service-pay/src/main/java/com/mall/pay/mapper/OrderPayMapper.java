package com.mall.pay.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.pay.entity.OrderPay;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 * 订单支付记录表 Mapper 接口
 * </p>
 *
 * @author amd
 * @since 2025-11-03
 */
@Mapper
public interface OrderPayMapper extends BaseMapper<OrderPay> {

    @Select("SELECT pay_amount,trade_no FROM order_pay WHERE order_id = #{orderId}")
    OrderPay findByOrderId(@Param("orderId") String orderId);
}
