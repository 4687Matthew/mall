package com.mall.seckill.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.api.search.feign.SearchFeignClient;
import com.mall.api.search.model.SeckillGood;
import com.mall.seckill.entity.SeckillItem;
import com.mall.seckill.mapper.SeckillItemMapper;
import com.mall.seckill.service.ISeckillItemService;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RSemaphore;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 秒杀商品项表 服务实现类
 * </p>
 *
 * @author amd
 * @since 2025-11-26
 */
@Service
@RequiredArgsConstructor
public class SeckillItemServiceImpl extends ServiceImpl<SeckillItemMapper, SeckillItem> implements ISeckillItemService {

    private final SearchFeignClient searchFeignClient;

    private final SeckillItemMapper seckillItemMapper;

    private final RedisTemplate<Object,Object> redisTemplate;

    private final RedissonClient redissonClient;

    @Override
    public void addEs() {
        List<SeckillGood> seckillGoodList = seckillItemMapper.toSeckillGoodList();
        seckillGoodList.forEach(searchFeignClient::seckillGoodAdd);
    }

    @Override
    public SeckillGood getseckillGood(String skuId) {
        return seckillItemMapper.toSeckillGood(skuId);
    }

    @Override
    public Void isHotGood(String spuId) {
        // 1. 锁定库存
        QueryWrapper<SeckillItem> lockQw = new QueryWrapper<>();
        lockQw.eq("spu_id", spuId)
                .eq("islock", 0)
                .gt("stock_count", 0);
        SeckillItem setLock = new SeckillItem();
        setLock.setIslock(1);
        int lockedRows = baseMapper.update(setLock, lockQw);

        if (lockedRows > 0) {
            lockQw.clear();
            lockQw.eq("spu_id", spuId).eq("islock", 1);
            int lockedStock = baseMapper.selectList(lockQw)
                    .stream()
                    .mapToInt(SeckillItem::getStockCount)
                    .sum();

            // 3. 热点标记（网关用）
            redisTemplate.boundHashOps("seckillItem").put(spuId, lockedStock);

            // 4. 令牌桶初始容量 = 锁定库存（允许每秒突刺 = 库存数）
            String bucketKey = "seckill:bucket:" + spuId;
            redisTemplate.delete(bucketKey);
            redisTemplate.opsForValue().set(bucketKey, String.valueOf(lockedStock), Duration.ofSeconds(60));

            // 5. 信号量 = 总通行证数 = 锁定库存
            String semKey = "seckill:sem:" + spuId;
            RSemaphore semaphore = redissonClient.getSemaphore(semKey);
            semaphore.delete();
            semaphore.trySetPermits(lockedStock);
        }
        return null;
    }

    @Override
    public List<String> selectHotSpus() {
        QueryWrapper<SeckillItem> lockQw = new QueryWrapper<>();
        lockQw.eq("islock", 1);
        return baseMapper.selectList(lockQw).stream().map(SeckillItem::getSpuId).collect(Collectors.toList());
    }

    @Override
    public void unlockSpus(List<String> lockedSpus) {
        QueryWrapper<SeckillItem> lockQw = new QueryWrapper<>();
        lockQw.in("spu_id", lockedSpus);
        SeckillItem setLock = new SeckillItem();
        setLock.setIslock(0);
        baseMapper.update(setLock, lockQw);
        redisTemplate.boundHashOps("seckillItem").delete(lockedSpus);
    }
}
