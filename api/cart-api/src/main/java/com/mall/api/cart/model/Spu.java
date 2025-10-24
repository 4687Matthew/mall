package com.mall.api.cart.model;

import com.mall.api.common.vo.SalePropertyVo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Spu {

    @Id
    private String _id;
    /** 当前页 SKU 列表 */
    private List<Sku> data;
    /** 销售属性面板（原 attrParse 结果） */
    private List<SalePropertyVo> saleProperties;

}
