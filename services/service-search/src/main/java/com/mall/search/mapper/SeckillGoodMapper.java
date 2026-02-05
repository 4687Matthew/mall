package com.mall.search.mapper;

import com.mall.api.search.model.SeckillGood;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface SeckillGoodMapper extends ElasticsearchRepository<SeckillGood,String> {
}
