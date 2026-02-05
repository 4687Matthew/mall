package com.mall.seckill.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.seckill.entity.SeckillOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 秒杀订单表 Mapper 接口
 * </p>
 *
 * @author amd
 * @since 2025-11-26
 */
@Mapper
public interface SeckillOrderMapper extends BaseMapper<SeckillOrder> {

}
