package com.mall.api.cart.feign.fallback;

import com.mall.api.cart.dto.CartDTO;
import com.mall.api.cart.feign.CartFeignClient;
import com.mall.api.cart.model.Cart;
import com.mall.api.cart.model.Sku;
import com.mall.common.Result;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CartFeignClientFallback implements CartFeignClient {
    @Override
    public Result<List<CartDTO>> find() {
        return null;
    }

    @Override
    public Result<Void> delete(Cart cart) {
        return null;
    }

    @Override
    public Result<List<Sku>> summary() {
        return null;
    }
}
