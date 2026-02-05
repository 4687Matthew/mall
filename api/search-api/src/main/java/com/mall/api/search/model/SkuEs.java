package com.mall.api.search.model;

import com.mall.money.Money;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Document(indexName = "shopsearch")
public class SkuEs {

    @Id
    private String id;
    @Field(type = FieldType.Text, analyzer = "ik_smart", searchAnalyzer = "ik_smart")
    private String name;
    @Money
    private Long price;
    @Money
    private Long oldPrice;
    private Integer num;
    private String image;
    private List<String> images;
    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second)
    private LocalDateTime createTime;
    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second)
    private LocalDateTime updateTime;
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
    @Schema(description = "乐观锁")
    private Integer version;

    //属性映射
    private Map<String,String> attrMap;
}
