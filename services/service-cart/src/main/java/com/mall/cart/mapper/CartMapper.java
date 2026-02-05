package com.mall.cart.mapper;


import com.mall.api.cart.model.Cart;
import com.mall.cart.dto.SpuCount;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Set;

public interface CartMapper extends MongoRepository<Cart,String> {

    List<Cart> findAllBySkuIdIn(List<String> skuIds);

    @Aggregation({
            "{ $match: { spuId: { $in: ?0 } } }",
            "{ $group: { _id: '$spuId', count: { $sum: 1 } } }"
    })
    List<SpuCount> countRemainingSkuBySpuIds(Set<String> spuIds);

    Cart findBySkuId(String oldSkuId);
}
