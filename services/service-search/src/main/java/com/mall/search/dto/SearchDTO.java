package com.mall.search.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

@Data
@Schema(description = "SKU 搜索条件")
public class SearchDTO {

    @Schema(description = "skuId")
    private String id;

    @Schema(description = "商品名称关键字")
    private String keyword;

    @Schema(description = "当前页", example = "1")
    private Integer pageNo = 1;

    @Schema(description = "页面大小", example = "20")
    private Integer pageSize = 20;

    @Schema(description = "skuId")
    private String skuId;

    @Schema(description = "spuId")
    private String spuId;

    @Schema(description = "品牌Id")
    private String brandId;

    @Schema(description = "分类Id")
    private String categoryId;

    @Schema(description = "秒杀活动Id")
    private String activityId;

    @Schema(description = "价格区间，例：1_500 / 100_ / _500")
    private String priceRange;

    @Schema(description = "排序字段，目前支持：price、updateTime", example = "price")
    private String sortField;

    @Schema(description = "排序方式，asc（升序）/ desc（降序）", example = "desc")
    private String sortOrder;

    @Schema(description = "动态属性，key=属性名，value=属性值")
    private Map<String, String> attrs;   // 对应原来的 attr_*

}