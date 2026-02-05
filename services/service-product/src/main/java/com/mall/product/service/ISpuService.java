package com.mall.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.entity.Spu;
import com.mall.product.dto.SpuDto;

import java.io.IOException;

/**
 * <p>
 * SPU表（标准产品单位） 服务类
 * </p>
 *
 * @author amd
 * @since 2025-10-12
 */
public interface ISpuService extends IService<Spu> {

    SpuDto findGoods(String spuId,Boolean isSeckill);

    String productDetailHTML(String spuId,Boolean isSeckill) throws IOException;
}
