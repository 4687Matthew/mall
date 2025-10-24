package com.mall.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class SkuDto {

    private String id;
    private String name;
    private Integer price;
    private Integer num;
    private String image;
    private List<String> images;
    private Date createTime;
    private Date updateTime;
    private String spuId;
    private String categoryId;
    private String categoryName;
    private String brandId;
    private String brandName;
    private String skuAttribute;
    private Integer status;

}
