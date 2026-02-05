package com.mall.search.sevice;

import com.mall.api.search.model.SkuEs;
import com.mall.api.search.vo.ShopSearchVo;

import java.util.Map;

public interface SkuSearchService {

    //增加索引
    void add(SkuEs skuEs);
    //删除索引
    void del(String id);

    ShopSearchVo<SkuEs> search(Map<String, Object> searchMap);

}
