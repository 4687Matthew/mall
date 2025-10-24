package com.mall.api.cart.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;

import java.util.Date;
import java.util.Map;

@Data
public class Sku {

    @Id
    private String id;
    private String name;
    private Integer price;
    private Integer num;
    private String image;
    private Date updateTime;
    private String spuId;
    //属性映射
    private Map<String,String> attrMap;
}

