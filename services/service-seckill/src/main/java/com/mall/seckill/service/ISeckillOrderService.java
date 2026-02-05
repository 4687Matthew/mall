package com.mall.seckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.seckill.entity.SeckillOrder;
import com.mall.seckill.vo.OrderResult;

/**
 * <p>
 * 秒杀订单表 服务类
 * </p>
 *
 * @author amd
 * @since 2025-11-26
 */
public interface ISeckillOrderService extends IService<SeckillOrder> {

    OrderResult creatOrder(String skuId,Integer num);

    Integer addHotOrder(String token,String spuId, String skuId, int num);

}
