package com.mall.api.search.feign.fallback;

import com.mall.dto.SkuDto;
import com.mall.api.search.feign.SkuFeignClient;

public class SkuClientFallback implements SkuFeignClient {

    @Override
    public SkuDto getSkuDto(String id) {
        return null;
    }

}
