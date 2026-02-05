package com.mall.api.cart.feign;

import com.mall.api.cart.dto.CartDTO;
import com.mall.api.cart.feign.fallback.CartFeignClientFallback;
import com.mall.api.cart.model.Cart;
import com.mall.api.cart.model.Sku;
import com.mall.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "service-cart", path = "/cart", fallback = CartFeignClientFallback.class)
public interface CartFeignClient {

    @GetMapping("find")
    Result<List<CartDTO>> find();

    @DeleteMapping("delete")
    Result<Void> delete(@RequestBody Cart cart);

    @GetMapping("summary")
    Result<List<Sku>> summary();

}
