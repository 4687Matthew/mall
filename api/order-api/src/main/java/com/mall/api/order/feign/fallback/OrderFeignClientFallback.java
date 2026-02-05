package com.mall.api.order.feign.fallback;

import com.mall.api.order.entity.OrderHeader;
import com.mall.api.order.entity.OrderRefund;
import com.mall.api.order.feign.OrderFeignClient;
import com.mall.common.Result;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderFeignClientFallback implements OrderFeignClient {

    @Override
    public Result<Boolean> refundExists(String refundId) {
        return Result.error(500,"失败",false);
    }

    @Override
    public void updateRefundStatus(OrderRefund dto) {

    }

    @Override
    public Result<List<String>> getSkuIdByOrderId(String orderId) {
        return null;
    }

    @Override
    public void updateOrderStatus(OrderHeader orderHeader) {

    }
}
