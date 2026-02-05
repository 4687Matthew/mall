package com.mall.seckill.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.api.search.model.SeckillGood;
import com.mall.seckill.entity.SeckillItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 秒杀商品项表 Mapper 接口
 * </p>
 *
 * @author amd
 * @since 2025-11-26
 */
@Mapper
public interface SeckillItemMapper extends BaseMapper<SeckillItem> {

    List<SeckillGood> toSeckillGoodList();

    SeckillGood toSeckillGood(@Param("skuId") String skuId);
}
