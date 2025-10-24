package com.mall.order.vo;

import com.mall.api.search.model.SkuEs;
import com.mall.dto.UserAddressDto;
import lombok.Data;

import java.util.List;

@Data
public class OrderResult {

    private UserAddressDto userAddresses;
    private List<SkuEs> goods;
    private OrderSummary summary;

}
