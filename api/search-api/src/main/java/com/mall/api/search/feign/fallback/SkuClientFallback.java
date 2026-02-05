package com.mall.api.search.feign.fallback;

import com.mall.api.search.dto.SkuDto;
import com.mall.api.search.feign.SkuFeignClient;
import org.springframework.stereotype.Component;

@Component
public class SkuClientFallback implements SkuFeignClient {

    @Override
    public SkuDto getSkuDto(String id) {
        return null;
    }

}
