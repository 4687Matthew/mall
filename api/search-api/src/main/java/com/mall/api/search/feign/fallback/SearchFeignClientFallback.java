package com.mall.api.search.feign.fallback;

import com.mall.api.search.feign.SearchFeignClient;
import com.mall.api.search.model.SeckillGood;
import com.mall.api.search.model.SkuEs;
import com.mall.common.Result;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SearchFeignClientFallback implements SearchFeignClient {

    @Override
    public Result<String> skuAdd(SkuEs skuEs) {
        return null;
    }

    @Override
    public Result<String> skuDel(String id) {
        return null;
    }

    @Override
    public Result<Map<String, Object>> skuSearch(Map<String, Object> searchMap) {
        return null;
    }

    @Override
    public Result<String> seckillGoodAdd(SeckillGood seckillGood) {
        return null;
    }

    @Override
    public Result<String> seckillGoodDel(String id) {
        return null;
    }

    @Override
    public Result<Map<String, Object>> seckillGoodSearch(Map<String, Object> searchMap) {
        return null;
    }
}
