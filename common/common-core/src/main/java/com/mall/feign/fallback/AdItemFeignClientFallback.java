package com.mall.feign.fallback;

import com.mall.common.Result;
import com.mall.entity.Sku;
import com.mall.feign.AdItemFeignClient;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

public class AdItemFeignClientFallback  implements AdItemFeignClient {

    @Override
    public Result<Boolean> delByType(String type) {
        return null;
    }

    @Override
    public Result<List<Sku>> handleTypeBySku(@RequestParam("request") String request,
                                             @RequestParam("skuId") String skuId) {
        return null;
    }

}
