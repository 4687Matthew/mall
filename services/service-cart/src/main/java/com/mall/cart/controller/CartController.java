package com.mall.cart.controller;

import com.mall.api.cart.dto.CartDTO;
import com.mall.api.cart.model.Cart;
import com.mall.cart.service.ICartService;
import com.mall.common.Result;
import jakarta.annotation.Resource;
import org.apache.ibatis.annotations.Delete;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("cart")
public class CartController {

    @Resource
    private ICartService cartService;

    @PostMapping("add")
    public Result<Void> add(@RequestBody CartDTO cartDTO){
        cartService.add(cartDTO);
        return Result.success();
    }

    @PutMapping("update")
    public Result<Void> update(@RequestBody Cart cart){
        cartService.update(cart);
        return Result.success();
    }

    @GetMapping("find")
    public Result<List<CartDTO>> find(@RequestParam("userName") String userName){
        return Result.success(cartService.find(userName));
    }

    @DeleteMapping("delete")
    public Result<Void> delete(@RequestBody Cart cart){
        cartService.delete(cart);
        return Result.success();
    }

}
