package com.mall.api.search.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mall.api.common.interfaces.Priceable;
import com.mall.money.Money;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;
import java.util.Map;

@Data
@Document(indexName = "seckillgood")
public class SeckillGood implements Priceable {

    @Id
    private String id;                            // 商品唯一标识

    @Field(type = FieldType.Keyword)
    private String image;                     // 商品图片 URL
    private List<String> images;

    @Field(type = FieldType.Text, analyzer = "ik_smart", searchAnalyzer = "ik_smart")
    private String name;                        // 商品名称（支持中文分词）

    @Field(type = FieldType.Integer)
    private Integer percent;                    // 已抢购百分比 0-100

    @Money
    private Long price;

    @Money
    private Long oldPrice;

    @Field(type = FieldType.Integer)
    private Integer num;

    private String activityId;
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
    //属性映射
    private Map<String,String> attrMap;

    @Transient//额外属性
    @JsonProperty
    private Integer count;

    @Money
    @Transient               // 1. 不持久化
    @JsonProperty             // 2. 让 Jackson 把它当属性序列化
    private Long totalPrice;

    @Money
    @Transient
    @JsonProperty
    private Long totalPayPrice;

    /**
     * 手动触发计算，建议在组装订单时统一调用
     */
    public void calc() {
        this.totalPrice = (this.price == null || this.count == null)
                ? 0 : this.price * this.count;
        // 先按总价，后续可减优惠
        this.totalPayPrice = this.totalPrice;
    }
}
