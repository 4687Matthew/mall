package com.mall.search.sevice;

import com.mall.api.search.model.SeckillGood;
import com.mall.api.search.vo.ShopSearchVo;

import java.util.Map;

public interface SeckillGoodService {

    //增加索引
    void add(SeckillGood seckillGood);
    //删除索引
    void del(String id);

    ShopSearchVo<SeckillGood> search(Map<String, Object> searchMap);

}
