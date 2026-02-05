package com.mall.api.product.feign.fallback;

import com.mall.api.product.dto.DeductStockDTO;
import com.mall.api.product.feign.SkuFeignClient;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SkuFeignClientFallback implements SkuFeignClient {

    @Override
    public List<DeductStockDTO> deductStockBatch(List<DeductStockDTO> list) {
        return List.of();
    }
}
