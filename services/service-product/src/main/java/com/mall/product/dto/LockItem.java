package com.mall.product.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LockItem {
    private String id;
    private Integer deductCount;
    private Integer version;
}
