package com.mall.service.druid.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.api.druid.model.HotGoods;
import com.mall.api.druid.util.DruidPage;
import com.mall.api.druid.util.TimeUtil;
import com.mall.service.druid.mapper.HotGoodsMapper;
import com.mall.service.druid.service.IHotGoodsService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HotGoodsServiceImpl extends ServiceImpl<HotGoodsMapper, HotGoods> implements IHotGoodsService {

    @Override
    public List<HotGoods> top(int size) {
        return baseMapper.top(size);
    }

    @Override
    public DruidPage<List<HotGoods>> pageList(Integer page, Integer size) {
        //计算偏移量
        DruidPage<List<HotGoods>> druidPage = new DruidPage<>(page, size);
        //查询总数
        Long total = baseMapper.selectCount(null);
        //查询集合
        List<HotGoods> hotGoodsList = baseMapper.pageList(druidPage.getOffset(),size);
        return druidPage.Pages(hotGoodsList,total);
    }

    @Override
    public DruidPage<List<HotGoods>> pageListSort(Integer page, Integer size, Integer sort, Integer sortType) {
        //计算偏移量
        DruidPage<List<HotGoods>> druidPage = new DruidPage<>(page, size);
        //查询总数
        Long total = baseMapper.selectCount(null);
        //查询集合
        List<HotGoods> hotGoodsList = baseMapper.pageListSort(druidPage.getOffset(),size,sort,sortType);
        return druidPage.Pages(hotGoodsList,total);
    }

    @Override
    public List<HotGoods> search(Integer size, Integer num, String unit) {
        String formatOffsetTime = TimeUtil.formatOffsetTime(unit, num);
        return baseMapper.search(size,formatOffsetTime);
    }

    @Override
    public List<HotGoods> searchExclude(Integer size, Integer num, String unit, List<String> uris) {
        String formatOffsetTime = TimeUtil.formatOffsetTime(unit, num);
        String urisStr = StringUtils.join(uris, "','");
        return baseMapper.searchExclude(size,formatOffsetTime,urisStr);
    }

    @Override
    public List<HotGoods> searchHotGoods(Integer size, Integer num, String unit, List<String> uris, Integer max) {
        String formatOffsetTime = TimeUtil.formatOffsetTime(unit, num);
        String urisStr = StringUtils.join(uris, "','");
        return baseMapper.searchHotGoods(size,formatOffsetTime,urisStr,max);
    }

}
