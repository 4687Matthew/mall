package com.mall.seckill.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.api.common.interfaces.Priceable;
import com.mall.api.search.model.SeckillGood;
import com.mall.api.user.dto.UserAddressDto;
import com.mall.seckill.client.AsyncOrderClient;
import com.mall.seckill.entity.SeckillItem;
import com.mall.seckill.entity.SeckillOrder;
import com.mall.seckill.mapper.SeckillItemMapper;
import com.mall.seckill.mapper.SeckillOrderMapper;
import com.mall.seckill.service.ISeckillOrderService;
import com.mall.seckill.vo.OrderResult;
import com.mall.seckill.vo.OrderSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 秒杀订单表 服务实现类
 * </p>
 *
 * @author amd
 * @since 2025-11-26
 */
@Service
@RequiredArgsConstructor
public class SeckillOrderServiceImpl extends ServiceImpl<SeckillOrderMapper, SeckillOrder> implements ISeckillOrderService {

    private final AsyncOrderClient asyncOrderClient;

    private final RedisTemplate<Object, Object> redisTemplate;

    private final SeckillItemMapper seckillItemMapper;

    @Override
    public OrderResult creatOrder(String skuId,Integer num) {
        // 并行发起两个远程调用
        CompletableFuture<List<SeckillGood>> skuFuture = asyncOrderClient.getSeckill(skuId);
        CompletableFuture<List<UserAddressDto>> addrFuture = asyncOrderClient.getAddresses();

        // 等待全部完成（最多等 3 秒，可自定义）
        try {
            CompletableFuture.allOf(skuFuture, addrFuture).get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new RuntimeException("聚合远程数据超时", e);
        }

        // 获取结果
        List<SeckillGood> seckill = skuFuture.join();
        seckill.forEach(seckillItem -> seckillItem.setCount(num));
        List<UserAddressDto> addresses = addrFuture.join();

        // 2. 组装返回对象
        return OrderResult.builder()
                .goods(seckill)
                .userAddresses(addresses)
                .summary(buildOrderSummary(seckill))
                .build();
    }

    private OrderSummary buildOrderSummary(List<? extends Priceable> seckill) {

        seckill.forEach(Priceable::calc);

        // 1. 总件数
        int goodsCount = seckill.stream()
                .mapToInt(s -> s.getCount() == null ? 0 : s.getCount())
                .sum();

        // 2. 商品总价（分）
        Long totalFee = seckill.stream()
                .mapToLong(s -> s.getTotalPrice() == null ? 0L : s.getTotalPrice())
                .sum();

        // 3. 运费（分）——这里先按 0，后续可按模板/地址调整
        Long postFee = 0L;

        // 4. 应付总额（分）
        Long payFee = totalFee + postFee;

        return OrderSummary.builder()
                .goodsCount(goodsCount)
                .totalPrice(totalFee)
                .postFee(postFee)
                .totalPayPrice(payFee)
                .build();
    }

    @Override
    public Integer addHotOrder(String token,String spuId, String skuId, int num) {

        Object storeCount = redisTemplate.boundHashOps("seckillItem").get(spuId);
        if (Objects.isNull(storeCount) || Integer.parseInt(storeCount.toString()) < num) {
            return SeckillItem.Status.STORE_NOT_FULL;
        }

        CompletableFuture<List<SeckillGood>> seckill = asyncOrderClient.getSeckill(skuId);
        try {
            CompletableFuture.allOf(seckill).get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new RuntimeException("聚合远程数据超时", e);
        }

        String userId = StpUtil.getLoginIdByToken(token).toString();
        List<SeckillGood> seckillGoods = seckill.join();
        SeckillOrder seckillOrder = new SeckillOrder();
        seckillOrder.setItemId(skuId);
        seckillOrder.setPayAmount(seckillGoods.get(0).getPrice()*num);
        seckillOrder.setUserId(userId);
        baseMapper.insert(seckillOrder);

        Long lastStoreCount = redisTemplate.boundHashOps("seckillItem").increment(spuId, -num);
        if( lastStoreCount != null && lastStoreCount <= 0){

            seckillItemMapper.update(
                    null,
                    new UpdateWrapper<SeckillItem>()
                            .set("stock_count", 0)
                            .eq("sku_id", skuId)
            );
        }
        return SeckillItem.Status.STORE_FULL_ORDER_SUCCESS;
    }

}
