package com.mall.product.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.api.common.vo.SalePropertyVo;
import com.mall.api.product.vo.SubCategory;
import com.mall.api.search.feign.SearchFeignClient;
import com.mall.common.Result;
import com.mall.product.entity.Category;
import com.mall.product.mapper.CategoryMapper;
import com.mall.product.service.ICategoryService;
import com.mall.product.vo.CategoryVo;
import com.mall.product.vo.SubCategoryFilterVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 商品分类表 服务实现类
 * </p>
 *
 * @author amd
 * @since 2025-09-25
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements ICategoryService {

    @Resource
    private SearchFeignClient searchFeignClient;

    @Override
    public List<CategoryVo> findCategory() {
        List<Category> categoryList = baseMapper.selectList(null);
        // 先拿一级
        List<CategoryVo> oneList = categoryList.stream()
                .filter(c -> c.getParentId() == 0L)
                .map(c1 -> {
                    CategoryVo vo = new CategoryVo();
                    vo.setId(String.valueOf(c1.getId()));
                    vo.setName(c1.getName());
                    vo.setChildren(new ArrayList<>()); // 预留
                    return vo;
                })
                .collect(Collectors.toList());

        // 一级 id -> vo 映射，方便放二级
        Map<Long, CategoryVo> oneMap = oneList.stream()
                .collect(Collectors.toMap(
                        vo -> Long.parseLong(vo.getId()),   // key
                        Function.identity()                 // value → 元素本身
                ));

        // 再放二级
        categoryList.stream()
                .filter(c -> c.getParentId() != 0L)
                .forEach(c2 -> {
                    SubCategory sub = new SubCategory();
                    sub.setId(String.valueOf(c2.getId()));
                    sub.setName(c2.getName());

                    CategoryVo parent = oneMap.get(c2.getParentId());
                    if (parent != null) parent.getChildren().add(sub);
                });

        return oneList;
    }

    @Override
    public SubCategoryFilterVo findSubCategory(String id) {
        // 1. 基本信息
        SubCategory po = baseMapper.selectCategoryWithParent(id);
        SubCategoryFilterVo vo = new SubCategoryFilterVo();

        // 2. 品牌
        vo.setBrands(baseMapper.selectBrandsByCategory(id));

        Result<Map<String, Object>> searched = searchFeignClient.skuSearch(Map.of("categoryId", po.getId()));

        vo.setId(po.getId());
        vo.setName(po.getName());
        vo.setPicture(po.getPicture());
        vo.setParentId(po.getParentId());
        vo.setParentName(po.getParentName());
//        vo.setGoods((List<SkuEs>) searched.getResult().get("data"));
        vo.setSaleProperties((List<SalePropertyVo>) searched.getResult().get("saleProperties"));

        return vo;
    }

}
