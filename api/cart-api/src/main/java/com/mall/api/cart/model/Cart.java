package com.mall.api.cart.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "cart")
public class Cart {

    @Id
    private String _id;
    @Indexed
    private String userName;
    private String skuId;
    private String spuId;
    private Integer stock;
    private Integer count;
    private Boolean isEffective;
    private Boolean selected;
    private Boolean isSeckill;

}
