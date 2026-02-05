package com.mall.api.cart.dto;

import com.mall.api.cart.model.Sku;
import com.mall.api.common.vo.SalePropertyVo;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.util.List;

@Data
public class CartDTO {

    @Id
    private String _id;
    private String userName;
    private String skuId;
    private String spuId;
    private Integer stock;
    private Integer count;
    private Boolean isEffective;
    private Boolean selected;
    private Boolean isSeckill;

    /** 当前页 SKU 列表 */
    private List<Sku> data;
    /** 销售属性面板（原 attrParse 结果） */
    private List<SalePropertyVo> saleProperties;

}
