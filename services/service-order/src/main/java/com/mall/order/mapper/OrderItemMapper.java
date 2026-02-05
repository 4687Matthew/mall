package com.mall.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.order.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 订单项表 Mapper 接口
 * </p>
 *
 * @author amd
 * @since 2025-10-20
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {

    @Select("SELECT sku_id FROM order_item where order_id = #{orderId}")
    List<String> getSkuIdByOrderId(@Param("orderId") String orderId);

    List<OrderItem> listByOrderIds(@Param("orderIds") Set<String> orderIds);
}
