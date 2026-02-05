package com.mall.api.search.feign;

import com.mall.api.search.feign.fallback.SearchFeignClientFallback;
import com.mall.api.search.model.SeckillGood;
import com.mall.api.search.model.SkuEs;
import com.mall.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "service-search", path = "/search", fallback = SearchFeignClientFallback.class)
public interface SearchFeignClient {

    @PostMapping("/sku/add")
    Result<String> skuAdd(@RequestBody SkuEs skuEs);

    @DeleteMapping("/sku/del/{id}")
    Result<String> skuDel(@PathVariable(value = "id") String id);

    @PostMapping("/sku")
    Result<Map<String, Object>> skuSearch(@RequestBody Map<String, Object> searchMap);

    @PostMapping("/seckillGood/add")
    Result<String> seckillGoodAdd(@RequestBody SeckillGood seckillGood);

    @DeleteMapping("/seckillGood/del/{id}")
    Result<String> seckillGoodDel(@PathVariable(value = "id") String id);

    @PostMapping("/seckillGood")
    Result<Map<String, Object>> seckillGoodSearch(@RequestBody Map<String, Object> searchMap);

}
