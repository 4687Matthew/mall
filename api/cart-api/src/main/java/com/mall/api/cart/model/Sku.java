package com.mall.api.cart.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mall.api.common.interfaces.Priceable;
import com.mall.money.Money;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;

import java.time.Instant;
import java.util.Map;

@Data
public class Sku implements Priceable {

    @Id
    private String id;
    private String name;
    @Money
    private Long price;
    private Integer num;
    private String image;
    private Instant updateTime;
    private String spuId;
    //属性映射
    private Map<String,String> attrMap;

    //额外属性
    @Transient
    @JsonProperty
    private Integer count;
    /* ===== 计算字段：落库时忽略，但返回给前端 ===== */
    @Money
    @Transient               // 1. 不持久化
    @JsonProperty             // 2. 让 Jackson 把它当属性序列化
    private Long totalPrice;

    @Money
    @Transient
    @JsonProperty
    private Long totalPayPrice;

    @Schema(description = "乐观锁")
    private Integer version;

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

