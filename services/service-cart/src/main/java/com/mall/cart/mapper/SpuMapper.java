package com.mall.cart.mapper;

import com.mall.api.cart.model.Spu;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.data.mongodb.repository.MongoRepository;

@Mapper
public interface SpuMapper extends MongoRepository<Spu,String> {

}