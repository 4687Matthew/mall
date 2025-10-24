package com.mall.vo;

import lombok.Data;

@Data
public class RecommendGoods {
    private String id;
    private String name;
    private String desc;
    private String price;
    private String picture;
    private Integer orderNum;
}
