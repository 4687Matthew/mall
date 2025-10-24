package com.mall.api.search.vo;

import com.mall.api.common.vo.SalePropertyVo;
import com.mall.api.search.model.SkuEs;
import lombok.Data;

import java.util.List;

@Data
public class ShopSearchVo {

    /** 总条数（用于分页） */
    private Long total;

    /** 当前页 SKU 列表 */
    private List<SkuEs> data;

    /** 左侧分类筛选项 (key = categoryId) */
    private List<String> categoryList;

    /** 左侧品牌筛选项 (key = brandId) */
    private List<String> brandList;

    /** 销售属性面板（原 attrParse 结果） */
    private List<SalePropertyVo> saleProperties;

}
