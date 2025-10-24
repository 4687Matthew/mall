package com.mall.api.search.feign;

import com.mall.common.Result;
import com.mall.api.search.feign.fallback.SkuSearchFeignClientFallback;
import com.mall.api.search.model.SkuEs;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "search", url = "http://localhost:8084", path = "/search/sku", fallback = SkuSearchFeignClientFallback.class)
public interface SkuSearchFeignClient {

    @PostMapping("/add")
    Result<String> add(@RequestBody SkuEs skuEs);

    @DeleteMapping("/del/{id}")
    Result<String> del(@PathVariable(value = "id") String id);

    @PostMapping()
    Result<Map<String, Object>> search(@RequestBody Map<String, Object> searchMap);

}
