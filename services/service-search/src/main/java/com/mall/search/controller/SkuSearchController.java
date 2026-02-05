package com.mall.search.controller;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.mall.api.search.model.SkuEs;
import com.mall.api.search.vo.ShopSearchVo;
import com.mall.common.Result;
import com.mall.search.dto.SearchDTO;
import com.mall.search.sevice.SkuSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "SKU 搜索")
@RestController
@RequestMapping("/search/sku")
public class SkuSearchController {

    @Resource
    private SkuSearchService skuSearchService;

    @PostMapping
    @Operation(summary = "条件查询 SKU")
    public Result<ShopSearchVo<SkuEs>> search(@Valid @RequestBody SearchDTO dto) {
        // 1. 把 DTO 转成跟原来一模一样的 Map
        Map<String, Object> searchMap = BeanUtil.beanToMap(dto, false, true);
        // 2. 把 attrs 平铺成 attr_* 形式
        Map<String, String> attrs = dto.getAttrs();
        if (CollUtil.isNotEmpty(attrs)) {
            attrs.forEach((k, v) -> searchMap.put("attr_" + k, v));
        }
        searchMap.remove("attrs");   // 去掉中间字段
        return Result.success(skuSearchService.search(searchMap));
    }

    @PostMapping("/add")
    public Result<String> add(@RequestBody SkuEs skuEs){
        skuSearchService.add(skuEs);
        return Result.success();
    }

    @DeleteMapping("/del/{id}")
    public Result<String> del(@PathVariable(value = "id") String id){
        skuSearchService.del(id);
        return Result.success();
    }

}
