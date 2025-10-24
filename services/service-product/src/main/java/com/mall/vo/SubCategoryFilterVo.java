package com.mall.vo;

import com.mall.api.common.vo.SalePropertyVo;
import com.mall.entity.Brand;
import com.mall.api.search.model.SkuEs;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "二级类目筛选条件聚合 VO")
public class SubCategoryFilterVo {

    private String id;
    private String name;
    private String picture;
    private String parentId;
    private String parentName;

    /* 商品列表 */
    private List<SkuEs> goods;

    /* 品牌列表 */
    private List<Brand> brands;

    /* 销售属性（规格、颜色、数量...） */
    private List<SalePropertyVo> saleProperties;

}
