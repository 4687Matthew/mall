package com.mall.cart.service.impl;

import com.mall.api.cart.dto.CartDTO;
import com.mall.api.cart.model.Cart;
import com.mall.api.cart.model.Spu;
import com.mall.cart.mapper.CartMapper;
import com.mall.cart.mapper.SpuMapper;
import com.mall.cart.service.ICartService;
import jakarta.annotation.Resource;
import org.springframework.data.domain.Example;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements ICartService {

    @Resource
    private CartMapper cartMapper;

    @Resource
    private SpuMapper spuMapper;

    @Resource
    private MongoTemplate mongoTemplate;

    @Override
    public void add(CartDTO cartDTO) {
        Spu spu = new Spu(cartDTO.getSpuId(),cartDTO.getData(),cartDTO.getSaleProperties());
        spuMapper.save(spu);
        Cart cart = new Cart(cartDTO.getUserName()+cartDTO.getSpuId(),
                cartDTO.getUserName(),
                cartDTO.getSkuId(),
                cartDTO.getSpuId(),
                cartDTO.getStock(),
                cartDTO.getCount(),
                cartDTO.getIsEffective(),
                cartDTO.getSelected()
        );
        cartMapper.save(cart);
    }

    @Override
    public List<CartDTO> find(String userName) {
        // 1. 按 userName 查购物车
        Cart probe = new Cart();
        probe.setUserName(userName);
        Example<Cart> ex = Example.of(probe);
        List<Cart> carts = cartMapper.findAll(ex);

        if (carts.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 一次性把需要用到的 spu 全部查出来（避免 N+1）
        List<String> spuIds = carts.stream()
                .map(Cart::getSpuId)
                .distinct()
                .collect(Collectors.toList());
        Map<String, Spu> spuMap = spuMapper.findAllById(spuIds)
                .stream()
                .collect(Collectors.toMap(Spu::get_id, Function.identity()));

        // 3. 拼装 DTO
        return carts.stream()
                .map(cart -> {
                    Spu spu = spuMap.get(cart.getSpuId());
                    CartDTO dto = new CartDTO();
                    dto.set_id(cart.get_id());
                    dto.setUserName(cart.getUserName());
                    dto.setSkuId(cart.getSkuId());
                    dto.setSpuId(cart.getSpuId());
                    dto.setIsEffective(cart.getIsEffective());
                    dto.setStock(cart.getStock());
                    dto.setCount(cart.getCount());
                    dto.setSelected(cart.getSelected());
                    if (spu != null) {
                        dto.setData(spu.getData());
                        dto.setSaleProperties(spu.getSaleProperties());
                    }
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public void update(Cart cart) {
        String id = cart.getUserName() + cart.getSpuId();

        Update update = new Update();
        if (cart.getCount() != null) {
            update.set("count", cart.getCount());
        }
        if (cart.getSelected() != null) {
            update.set("selected", cart.getSelected());
        }
        if(cart.getSkuId() != null && !cart.getSkuId().isEmpty()){
            update.set("skuId", cart.getSkuId());
        }

        mongoTemplate.updateFirst(
                Query.query(Criteria.where("_id").is(id)),
                update,
                Cart.class
        );
    }

    @Override
    public void delete(Cart cart) {
        cartMapper.deleteById(cart.getUserName()+cart.getSpuId());
        spuMapper.deleteById(cart.getSpuId());
    }

}

