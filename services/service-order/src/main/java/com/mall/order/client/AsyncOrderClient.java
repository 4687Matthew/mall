package com.mall.order.client;

import com.mall.api.cart.feign.CartFeignClient;
import com.mall.api.cart.model.Sku;
import com.mall.api.user.dto.UserAddressDto;
import com.mall.api.user.feign.UserFeignClient;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;

@Component
public class AsyncOrderClient {

    @Resource
    private CartFeignClient cartFeignClient;

    @Resource
    private UserFeignClient userFeignClient;

    @Resource(name = "orderAsyncPool")
    private Executor orderAsyncPool;

    private static final Logger log = LoggerFactory.getLogger(AsyncOrderClient.class);

    @Async("orderAsyncPool")
    public CompletableFuture<List<Sku>> getSkus() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return cartFeignClient.summary().getResult();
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
