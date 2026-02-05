package com.mall.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.api.product.dto.DeductStockDTO;
import com.mall.api.search.dto.SkuDto;
import com.mall.entity.Sku;

import java.util.List;

/**
 * <p>
 * 商品表 服务类
 * </p>
 *
 * @author amd
 * @since 2025-09-04
 */
public interface ISkuService extends IService<Sku> {

    String getAdItemTypeById(String id);

    SkuDto toSkuDto(String id);

    List<SkuDto> toSkuDtoList(List<String> ids);

    List<DeductStockDTO> deductStockBatch(List<DeductStockDTO> list);
}
