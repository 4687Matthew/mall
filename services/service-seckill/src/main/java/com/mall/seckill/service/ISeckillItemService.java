package com.mall.seckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.api.search.model.SeckillGood;
import com.mall.seckill.entity.SeckillItem;

import java.util.List;

/**
 * <p>
 * 秒杀商品项表 服务类
 * </p>
 *
 * @author amd
 * @since 2025-11-26
 */
public interface ISeckillItemService extends IService<SeckillItem> {

    void addEs();

    SeckillGood getseckillGood(String skuId);

    Void isHotGood(String spuId);

    List<String> selectHotSpus();

    void unlockSpus(List<String> lockedSpus);
}
