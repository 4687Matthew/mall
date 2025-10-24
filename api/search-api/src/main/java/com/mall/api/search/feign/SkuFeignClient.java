package com.mall.api.search.feign;

import com.mall.dto.SkuDto;
import com.mall.api.search.feign.fallback.SkuClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "service-product", url = "http://localhost:9001", path = "/sku", fallback = SkuClientFallback.class)
public interface SkuFeignClient {

    @GetMapping("/skuDto/{id}")
    SkuDto getSkuDto(@PathVariable String id);

}
