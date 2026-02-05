package com.mall.cart.controller;

import com.mall.api.cart.dto.CartDTO;
import com.mall.api.cart.model.Cart;
import com.mall.api.cart.model.Sku;
import com.mall.cart.service.ICartService;
import com.mall.common.Result;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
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
    public Result<List<CartDTO>> find(){
        return Result.success(cartService.find());
    }

    @GetMapping("summary")
    public Result<List<Sku>> summary(HttpServletRequest request){
        Collections.list(request.getHeaderNames())
                .forEach(name -> log.info("{}: {}", name, request.getHeader(name)));
        return Result.success(cartService.summary());
    }

    @DeleteMapping("delete")
    public Result<Void> delete(@RequestBody List<String> spuIds){
        cartService.delete(spuIds);
        return Result.success();
    }

    @PutMapping("checkAllCart")
    public Result<Void> checkAllCart(@RequestBody List<String> skuIds, @RequestParam("selected") Boolean selected){
        cartService.checkAllCart(skuIds,selected);
        return Result.success();
    }

    @PutMapping("updateCartSku")
    public Result<Void> updateCartSku(@RequestBody Map<String,String> map){
        String oldSkuId = map.get("oldSkuId");
        String newSkuId = map.get("newSkuId");
        cartService.updateCartSku(oldSkuId,newSkuId);
        return Result.success();
    }

}
