package com.mall.seckill.vo;

import com.mall.api.search.model.SeckillGood;
import com.mall.api.user.dto.UserAddressDto;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class OrderResult {

    private List<UserAddressDto> userAddresses;
    private List<SeckillGood> goods;
    private OrderSummary summary;

}
