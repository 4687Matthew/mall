package com.mall.api.search.feign.fallback;

import com.mall.common.Result;
import com.mall.api.search.feign.SkuSearchFeignClient;
import com.mall.api.search.model.SkuEs;

import java.util.Map;

public class SkuSearchFeignClientFallback implements SkuSearchFeignClient {
    @Override
    public Result<String> add(SkuEs skuEs) {
        return null;
    }

    @Override
    public Result<String> del(String id) {
        return null;
    }

    @Override
    public Result<Map<String, Object>> search(Map<String, Object> searchMap) {
        return null;
    }
}
