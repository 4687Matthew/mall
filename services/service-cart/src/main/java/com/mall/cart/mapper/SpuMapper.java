package com.mall.cart.mapper;

import com.mall.api.cart.model.Spu;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SpuMapper extends MongoRepository<Spu,String> {

}