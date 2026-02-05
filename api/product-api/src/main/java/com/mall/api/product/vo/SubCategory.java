package com.mall.api.product.vo;

import lombok.Data;

@Data
public class SubCategory {
    private String id;
    private String name;
    private String picture;
    private String parentId;
    private String parentName;
}
