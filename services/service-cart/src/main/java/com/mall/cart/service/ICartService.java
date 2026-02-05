package com.mall.cart.service;

import com.mall.api.cart.dto.CartDTO;
import com.mall.api.cart.model.Cart;
import com.mall.api.cart.model.Sku;

import java.util.List;

public interface ICartService {

    void add(CartDTO cartDTO);

    List<CartDTO> find();

    void update(Cart cart);

    void delete(List<String> skuIds);

    List<Sku> summary();

    void checkAllCart(List<String> spuIds, Boolean selected);

    void updateCartSku(String oldSkuId, String newSkuId);
}
