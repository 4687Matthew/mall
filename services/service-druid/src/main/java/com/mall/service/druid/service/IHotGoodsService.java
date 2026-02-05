package com.mall.service.druid.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.api.druid.model.HotGoods;
import com.mall.api.druid.util.DruidPage;

import java.util.List;

public interface IHotGoodsService extends IService<HotGoods> {


    List<HotGoods> top(int size);

    DruidPage<List<HotGoods>> pageList(Integer page, Integer size);

    DruidPage<List<HotGoods>> pageListSort(Integer page, Integer size, Integer sort, Integer sortType);

    List<HotGoods> search(Integer size, Integer num, String unit);

    List<HotGoods> searchExclude(Integer size, Integer num, String unit, List<String> uris);

    List<HotGoods> searchHotGoods(Integer size, Integer num, String unit, List<String> uris, Integer max);
}
