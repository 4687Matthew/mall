package com.mall.api.druid.feign;


import com.mall.api.druid.feign.fallback.DruidFeignClientFallback;
import com.mall.api.druid.model.HotGoods;
import com.mall.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "service-druid", fallback = DruidFeignClientFallback.class)
public interface DruidFeignClient {

    @PostMapping("hotgood/searchHotGoods")
    Result<List<HotGoods>> searchHotGoods(@RequestParam("size") Integer size,
                                                 @RequestParam("num")  Integer num,
                                                 @RequestParam("unit") String unit,
                                                 @RequestParam("max") Integer max,
                                                 @RequestBody List<String> uris);

}
