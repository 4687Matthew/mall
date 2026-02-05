package com.mall.canal.listener;

import com.alibaba.fastjson2.JSON;
import com.mall.api.search.dto.SkuDto;
import com.mall.api.search.feign.SearchFeignClient;
import com.mall.api.search.feign.SkuFeignClient;
import com.mall.api.search.model.SkuEs;
import com.mall.entity.Sku;
import com.mall.feign.AdItemFeignClient;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import top.javatool.canal.client.annotation.CanalTable;
import top.javatool.canal.client.handler.EntryHandler;

import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
@Component
@CanalTable(value = "sku")
@AllArgsConstructor
public class SkuHandler implements EntryHandler<Sku> {

    private final AdItemFeignClient adItemFeignClient;
    private final SearchFeignClient searchFeignClient;
    private final SkuFeignClient skuFeignClient;
    @Qualifier("canalExecutor")          // ← 打在这里就够了
    private final ThreadPoolExecutor canalExecutor;

    /* ===================== insert ===================== */
    @Override
    public void insert(Sku u) {
        log.warn("新增 → {}", u);
        if (u.getStatus() == 1) {
            safeRun("insert-es", () -> {
                SkuDto skuDto = skuFeignClient.getSkuDto(String.valueOf(u.getId()));
                skuDto.setImages(u.getImageList());
                searchFeignClient.skuAdd(JSON.parseObject(JSON.toJSONString(skuDto), SkuEs.class));
            });
        }
    }

    /* ===================== update ===================== */
    @Override
    public void update(Sku old, Sku u) {
        log.warn(">>> 更新前: {}", old);
        log.warn(">>> 更新后: {}", u);

        // 1. 广告服务
        safeRun("adItemFeignClient-PUT",
                () -> adItemFeignClient.handleTypeBySku("PUT", String.valueOf(u.getId())));

        // 2. 搜索服务
        safeRun("searchFeignClient", () -> {
            if (u.getStatus() == 2) {           // 下架
                searchFeignClient.skuDel(String.valueOf(u.getId()));
            } else {                            // 新增/更新
                SkuDto skuDto = skuFeignClient.getSkuDto(String.valueOf(u.getId()));
                skuDto.setImages(u.getImageList());
                searchFeignClient.skuAdd(JSON.parseObject(JSON.toJSONString(skuDto), SkuEs.class));
            }
        });
    }

    /* ===================== delete ===================== */
    @Override
    public void delete(Sku u) {
        log.warn("删除 → {}", u);

        safeRun("adItemFeignClient-DELETE",
                () -> adItemFeignClient.handleTypeBySku("DELETE", String.valueOf(u.getId())));

        safeRun("searchFeignClient-del",
                () -> searchFeignClient.skuDel(String.valueOf(u.getId())));
    }

    /* ===================== 统一模板 ===================== */
    private void safeRun(String task, Runnable r) {
        canalExecutor.execute(() -> {
            try {
                // 简单重试 3 次，固定 500 ms 间隔
                int max = 3;
                for (int i = 1; i <= max; i++) {
                    try {
                        r.run();
                        return;                 // 成功直接返回
                    } catch (Exception e) {
                        log.warn("{} 第{}/{} 次失败: {}", task, i, max, e.getMessage());
                        if (i == max) throw e;  // 最后一次仍失败才向外抛
                        Thread.sleep(500);
                    }
                }
            } catch (Throwable t) {
                // 1. 报警
                log.error("{} 最终失败，进入补偿流程", task, t);
                // 2. 写入本地补偿表或发 MQ，由 CanalCompensateService 定时重试
                saveCompensateTask(task, t);
            }
        });
    }

    /* ===================== 补偿落地 ===================== */
    private void saveCompensateTask(String task, Throwable t) {
        // TODO
        // 示例：入库或发 MQ，根据公司中间件选型实现
        // retryMapper.insert(...);
    }
}
