package com.mall.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.order.entity.OrderAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 * 订单收货地址快照表 Mapper 接口
 * </p>
 *
 * @author amd
 * @since 2025-10-29
 */
@Mapper
public interface OrderAddressMapper extends BaseMapper<OrderAddress> {

    @Select("SELECT nickname,mobile,detail FROM order_address WHERE order_id=#{id}")
    OrderAddress selectByOrderId(@Param("id") String id);

}
