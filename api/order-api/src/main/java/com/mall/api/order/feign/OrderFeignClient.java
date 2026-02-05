package com.mall.api.order.feign;

import com.mall.api.order.entity.OrderHeader;
import com.mall.api.order.entity.OrderRefund;
import com.mall.api.order.feign.fallback.OrderFeignClientFallback;
import com.mall.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "service-order", fallback = OrderFeignClientFallback.class)
public interface OrderFeignClient {

    @GetMapping("/orderRefund/exists")
    Result<Boolean> refundExists(@RequestParam("refundId") String refundId);

    @PostMapping("/orderRefund/updateStatus")
    void updateRefundStatus(@RequestBody OrderRefund dto);

    @GetMapping("/orderitem")
    Result<List<String>> getSkuIdByOrderId(@RequestParam("orderId") String orderId);

    @PostMapping("/orderheader/updateStatus")
    void updateOrderStatus(@RequestBody OrderHeader orderHeader);
}
