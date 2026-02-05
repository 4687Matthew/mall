package com.mall.api.search.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SkuDto {

    private String id;
    private String name;
    private Long price;
    private Integer num;
    private String image;
    private List<String> images;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String spuId;
    private String categoryId;
    private String categoryName;
    private String brandId;
    private String brandName;
    private String skuAttribute;
    private Integer status;
    @Schema(description = "乐观锁")
    private Integer version;

}
