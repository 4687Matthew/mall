package com.mall.api.search.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
@Document(indexName = "shopsearch")
@Setting(settingPath = "/EsSettings/shopsearch.json")
public class SkuEs {

    @Id
    private String id;
    @Field(type = FieldType.Text)
    private String name;
    private Integer price;
    private Integer num;
    private String image;
    private List<String> images;
    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second)
    private Date createTime;
    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second)
    private Date updateTime;
    private String spuId;
    private String categoryId;
    //keyword不分词
    @Field(type = FieldType.Keyword)
    private String categoryName;
    private String brandId;
    @Field(type = FieldType.Keyword)
    private String brandName;
    @Field(type = FieldType.Text)
    private String skuAttribute;
    private Integer status;

    //属性映射
    private Map<String,String> attrMap;
}
