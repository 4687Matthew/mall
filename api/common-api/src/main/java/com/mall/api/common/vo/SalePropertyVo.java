package com.mall.api.common.vo;

import lombok.Data;

import java.util.List;

/**
 * 销售属性（前端筛选用）
 */
@Data
public class SalePropertyVo {
    /** 属性ID（随机UUID） */
    private String id;
    /** 属性名称（如：规格、颜色、数量） */
    private String name;
    /** 属性可选项列表 */
    private List<PropertyItemVo> properties;
}
