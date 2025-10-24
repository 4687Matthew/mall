package com.mall.vo;

import lombok.Data;

import java.util.List;

@Data
public class CategoryVo {
    private String id;
    private String name;
    private String picture;
    private List<SubCategory> children;   // 二级
    private List<RecommendGoods> goods;   // 推荐商品
}
