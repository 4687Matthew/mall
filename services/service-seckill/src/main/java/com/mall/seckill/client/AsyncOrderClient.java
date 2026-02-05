package com.mall.seckill.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mall.api.search.feign.SearchFeignClient;
import com.mall.api.search.model.SeckillGood;
import com.mall.api.user.dto.UserAddressDto;
import com.mall.api.user.feign.UserFeignClient;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;

@Component
@RequiredArgsConstructor
public class AsyncOrderClient {

    private final SearchFeignClient searchFeignClient;

    private final UserFeignClient userFeignClient;

    @Resource(name = "orderAsyncPool")
    private Executor orderAsyncPool;

    private static final Logger log = LoggerFactory.getLogger(AsyncOrderClient.class);

    @Async("orderAsyncPool")
    public CompletableFuture<List<SeckillGood>> getSeckill(String skuId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // 先取到原始 List<LinkedHashMap>
                List<?> raw = (List<?>) searchFeignClient.seckillGoodSearch(
                                Map.of("skuId", skuId))
                        .getResult()
                        .get("data");

                // 利用 ObjectMapper 转成目标类型
                ObjectMapper mapper = new ObjectMapper();
                return mapper.convertValue(raw, new TypeReference<>() {
                });
            } catch (Exception e) {
                log.error("Failed to fetch SKUs from CartFeignClient", e);
                throw new CompletionException(e); // 将异常封装为CompletionException，便于后续处理
            }
        }, orderAsyncPool);
    }

    @Async("orderAsyncPool")
    public CompletableFuture<List<UserAddressDto>> getAddresses() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return userFeignClient.getUserAddress().getResult();
            } catch (Exception e) {
                log.error("Failed to fetch user addresses from UserFeignClient", e);
                throw new CompletionException(e); // 将异常封装为CompletionException
            }
        }, orderAsyncPool);
    }

}
