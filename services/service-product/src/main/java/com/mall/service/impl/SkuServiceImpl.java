package com.mall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.dto.SkuDto;
import com.mall.entity.Sku;
import com.mall.mapper.SkuMapper;
import com.mall.service.ISkuService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 商品表 服务实现类
 * </p>
 *
 * @author amd
 * @since 2025-09-04
 */
@Service
public class SkuServiceImpl extends ServiceImpl<SkuMapper, Sku> implements ISkuService {

    @Override
    public String getAdItemTypeById(String id) {
        return baseMapper.getAdItemTypeById(id);
    }

    @Override
    public SkuDto toSkuDto(String id) {
        return baseMapper.toSkuDto(id);
    }

    @Override
    public List<SkuDto> toSkuDtoList(List<String> ids) {
        return baseMapper.toSkuDtoList(ids);
    }

}
