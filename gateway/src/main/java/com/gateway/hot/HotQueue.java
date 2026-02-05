package com.gateway.hot;

import com.alibaba.fastjson.JSON;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.redisson.api.RSemaphore;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class HotQueue {

    private final RedisTemplate<String, String> redisTemplate;
    private final RocketMQTemplate rocketMQTemplate;
    private final RedissonClient redissonClient;   // 新增

    @Getter
    public static class Status {
        public static final int NOT_HOT   = 0;
        public static final int HAS_QUEUE = 204;
        public static final int QUEUE_ING = 200;
        public static final int BUCKET_OVER = 429;   // 令牌桶拒掉
        public static final int SOLD_OUT  = 201;     // 信号量售罄
    }

    /**
     * 统一入口：热点判断 + 令牌桶限速 + 信号量限总量 + 防重 + 发 MQ
     * @return 状态码，网关直接拿去写 JSON
     */
    public int hotToQueue(String token, String spuId, String skuId, Integer num) {

        /* 1. 热点商品判断 */
        String hotStock = (String) redisTemplate.boundHashOps("seckillItem").get(spuId);
        if (hotStock == null) {
            return Status.NOT_HOT;   // 走正常下单
        }

        /* 2. 令牌桶限流（每秒速率）*/
        String bucketKey = "seckill:bucket:" + spuId;
        Long remain = redisTemplate.opsForValue().increment(bucketKey, -1);
        if (remain == null || remain < 0) {
            return Status.BUCKET_OVER; // 429
        } else {
            redisTemplate.expire(bucketKey, Duration.ofSeconds(60));
        }
        redisTemplate.expire(bucketKey, Duration.ofSeconds(1));

        /* 3. 信号量限总量（通行证）*/
        RSemaphore semaphore = redissonClient.getSemaphore("seckill:sem:" + spuId);
        if (!semaphore.tryAcquire(num)) {
            return Status.SOLD_OUT;    // 201
        }

        /* 4. 重复排队锁 */
        String lockKey = "hot:queue:uid:" + token;
        Boolean first = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", Duration.ofMinutes(3));
        if (Boolean.FALSE.equals(first)) {
            return Status.HAS_QUEUE;   // 204
        }

        /* 5. 构造消息并发送 MQ */
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("skuId", skuId);
        map.put("num", num);
        Message<String> message = MessageBuilder.withPayload(JSON.toJSONString(map)).build();
        rocketMQTemplate.send("hot-queue", message);

        return Status.QUEUE_ING;       // 200
    }
}