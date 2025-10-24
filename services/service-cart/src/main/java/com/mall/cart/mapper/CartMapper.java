package com.mall.cart.mapper;


import com.mall.api.cart.model.Cart;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;

@Mapper
public interface CartMapper extends MongoRepository<Cart,String> {

}
