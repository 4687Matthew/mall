package com.mall.seckill.task;

import com.mall.api.druid.feign.DruidFeignClient;
import com.mall.api.druid.model.HotGoods;
import com.mall.seckill.service.impl.SeckillItemServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.elasticjob.api.ShardingContext;
import org.apache.shardingsphere.elasticjob.simple.job.SimpleJob;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RefreshScope   // 支持配置热刷新
@RequiredArgsConstructor
public class DiscoverHotGoods implements SimpleJob {

    private final DruidFeignClient druidFeignClient;

    private final SeckillItemServiceImpl seckillItemService;

    @Value("${hot.size}")
    private Integer size;
    @Value("${hot.num}")
    private Integer num;
    @Value("${hot.unit}")
    private String unit;
    @Value("${hot.max}")
    private Integer max;

    @Override
    public void execute(ShardingContext shardingContext) {
        // 1. 旧热榜
        List<String> lockedSpus = seckillItemService.selectHotSpus();
        Set<String> oldHotSet = new HashSet<>(lockedSpus);

        log.info("oldHotSet:{}", oldHotSet);

        // 2. 新热榜
        List<HotGoods> searchHotGoods = druidFeignClient.searchHotGoods(size, num, unit, max, List.of()).getResult();
        Set<String> newHotSet = searchHotGoods.stream()
                .map(item -> getSpuFromUri(item.getUri()))
                .collect(Collectors.toSet());

        log.info("newHotSet:{}", newHotSet);

        // 3. 需要降温的 spu
        Set<String> toColdSet = new HashSet<>(oldHotSet);
        toColdSet.removeAll(newHotSet);
        if (!toColdSet.isEmpty()) {
            seckillItemService.unlockSpus(new ArrayList<>(toColdSet));
        }

        // 4. 需要升温的 spu（新热榜有、旧热榜无）
        Set<String> toHotSet = new HashSet<>(newHotSet);
        toHotSet.removeAll(oldHotSet);
        toHotSet.forEach(seckillItemService::isHotGood);

        log.info("toHotSet:{}", toHotSet);
    }

    private String getSpuFromUri(String uri){
        return uri.replaceAll("[^0-9]", "");
    }
}
