package com.mall.canal.listener;

import com.alibaba.fastjson2.JSON;
import com.mall.api.search.feign.SkuFeignClient;
import com.mall.api.search.feign.SkuSearchFeignClient;
import com.mall.dto.SkuDto;
import com.mall.entity.Sku;
import com.mall.feign.AdItemFeignClient;
import com.mall.api.search.model.SkuEs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import top.javatool.canal.client.annotation.CanalTable;
import top.javatool.canal.client.handler.EntryHandler;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RequiredArgsConstructor
@Slf4j
@Component
@CanalTable(value = "sku")
public class SkuHandler implements EntryHandler<Sku> {

    private final AdItemFeignClient adItemFeignClient;

    private final SkuSearchFeignClient skuSearchFeignClient;

    private final SkuFeignClient skuFeignClient;

    private static final ExecutorService POOL = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "sku-async-" + r.hashCode());
        t.setDaemon(true);          // 非守护线程也可，看你们运维规范
        return t;
    });

    @Override
    public void insert(Sku u) {
        log.warn("新增 → {}", u);
        if(u.getStatus() == 1){
            //将sku转成skuDto在转成skuEs
            SkuDto skuDto = skuFeignClient.getSkuDto(String.valueOf(u.getId()));
            skuDto.setImages(u.getImageList());
            skuSearchFeignClient.add(JSON.parseObject(JSON.toJSONString(skuDto), SkuEs.class));
        }
    }

    @Override
    public void update(Sku old, Sku u) {
        log.warn(">>> 更新前: {}", old);
        log.warn(">>> 更新后: {}", u);
        // 1. 广告服务
        POOL.execute(() -> adItemFeignClient.handleTypeBySku("PUT", String.valueOf(u.getId())));

        // 2. 搜索服务
        POOL.execute(() -> {
            if (u.getStatus() == 2) {
                skuSearchFeignClient.del(String.valueOf(u.getId()));
            } else {
                SkuDto skuDto = skuFeignClient.getSkuDto(String.valueOf(u.getId()));
                skuDto.setImages(u.getImageList());
                skuSearchFeignClient.add(JSON.parseObject(JSON.toJSONString(skuDto), SkuEs.class));
            }
        });
    }

    @Override
    public void delete(Sku u) {
        log.warn("删除 → {}", u);

        // 1. 广告服务
        POOL.execute(() -> adItemFeignClient.handleTypeBySku("DELETE", String.valueOf(u.getId())));

        // 2. 搜索服务
        POOL.execute(() -> skuSearchFeignClient.del(String.valueOf(u.getId())));
    }

}
