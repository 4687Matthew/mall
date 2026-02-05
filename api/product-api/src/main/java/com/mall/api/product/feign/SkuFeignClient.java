package com.mall.api.product.feign;

import com.mall.api.product.dto.DeductStockDTO;
import com.mall.api.product.feign.fallback.SkuFeignClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "service-product", path = "/sku", fallback = SkuFeignClientFallback.class)
public interface SkuFeignClient {

    @PostMapping("deductStockBatch")
    List<DeductStockDTO> deductStockBatch(@RequestBody List<DeductStockDTO> list);

}
