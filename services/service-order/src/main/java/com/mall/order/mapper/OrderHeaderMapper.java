package com.mall.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.api.order.entity.OrderHeader;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * <p>
 * 订单头表 Mapper 接口
 * </p>
 *
 * @author amd
 * @since 2025-10-20
 */
@Mapper
public interface OrderHeaderMapper extends BaseMapper<OrderHeader> {

    @Update("UPDATE order_header SET status = #{code} WHERE id = #{orderId}")
    int updateStatusById(@Param("orderId") String orderId, @Param("code") Byte code);

}
