package com.mall.api.druid.feign.fallback;


import com.mall.api.druid.feign.DruidFeignClient;
import com.mall.api.druid.model.HotGoods;
import com.mall.common.Result;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DruidFeignClientFallback implements DruidFeignClient {

    @Override
    public Result<List<HotGoods>> searchHotGoods(Integer size, Integer num, String unit, Integer max, List<String> uris) {
        return null;
    }
}
