package com.mall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.api.common.vo.SalePropertyVo;
import com.mall.common.Result;
import com.mall.dto.SpuDto;
import com.mall.entity.Brand;
import com.mall.entity.Spu;
import com.mall.mapper.SpuMapper;
import com.mall.api.search.feign.SkuSearchFeignClient;
import com.mall.api.search.model.SkuEs;
import com.mall.service.ISpuService;
import com.mall.vo.SubCategory;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * SPU表（标准产品单位） 服务实现类
 * </p>
 *
 * @author amd
 * @since 2025-10-12
 */
@Service
public class SpuServiceImpl extends ServiceImpl<SpuMapper, Spu> implements ISpuService {

    @Resource
    private SkuSearchFeignClient skuSearchFeignClient;

    @Override
    public SpuDto findGoods(String spuId) {
        Spu spu = baseMapper.selectById(spuId);
        Result<Map<String, Object>> searched = skuSearchFeignClient.search(Map.of("spuId", spuId));
        SubCategory subCategory = baseMapper.selectSubCategory(spu.getCategoryId());
        Brand brand = baseMapper.selectBrand(spu.getBrandId());
        SpuDto dto = new SpuDto();
        dto.setId(spu.getId());
        dto.setName(spu.getName());
        dto.setSubTitle(spu.getSubTitle());
        dto.setStatus(spu.getStatus());
        dto.setAuditStatus(spu.getAuditStatus());
        dto.setDetailHtml(spu.getDetailHtml());
        dto.setAfterService(spu.getAfterService());
        dto.setCreatedAt(spu.getCreatedAt());
        dto.setUpdatedAt(spu.getUpdatedAt());
        dto.setCategory(subCategory);
        dto.setBrand(brand);
        dto.setData((List<SkuEs>) searched.getResult().get("data"));
        dto.setSaleProperties((List<SalePropertyVo>) searched.getResult().get("saleProperties"));
        return dto;
    }
}
