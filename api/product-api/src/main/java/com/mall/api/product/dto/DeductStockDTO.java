package com.mall.api.product.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class DeductStockDTO {

    private String id;
    private Long price;
    private Integer count;

    public DeductStockDTO(String id, Integer count) {
        this.id = id;
        this.count = count;
    }

    public DeductStockDTO(String id, Long price) {
        this.id = id;
        this.price = price;
    }
}
