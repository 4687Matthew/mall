package com.mall.order.vo;

import com.mall.api.cart.model.Sku;
import com.mall.api.user.dto.UserAddressDto;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class OrderResult {

    private List<UserAddressDto> userAddresses;
    private List<Sku> goods;
    private OrderSummary summary;

}
