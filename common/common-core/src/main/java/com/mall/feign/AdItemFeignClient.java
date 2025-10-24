package com.mall.feign;

import com.mall.common.Result;
import com.mall.entity.Sku;
import com.mall.feign.fallback.AdItemFeignClientFallback;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "aditem", url = "http://localhost:8080", path = "/aditems", fallback = AdItemFeignClientFallback.class)
public interface AdItemFeignClient {

    @CacheEvict(value = "SkusByType", key = "#type")
    @DeleteMapping("delByType")
    Result<Boolean> delByType(@RequestParam("type") String type);

    @PutMapping(value = "updateTypeBySku")
    Result<List<Sku>> handleTypeBySku(@RequestParam("request") String request,
                                      @RequestParam("skuId") String skuId);

}
