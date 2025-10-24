package com.mall.cart.service;

import com.mall.api.cart.dto.CartDTO;
import com.mall.api.cart.model.Cart;

import java.util.List;

public interface ICartService {

    void add(CartDTO cartDTO);

    List<CartDTO> find(String userName);

    void update(Cart cart);

    void delete(Cart cart);
}
