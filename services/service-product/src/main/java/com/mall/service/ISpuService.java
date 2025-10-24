package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.dto.SpuDto;
import com.mall.entity.Spu;

/**
 * <p>
 * SPU表（标准产品单位） 服务类
 * </p>
 *
 * @author amd
 * @since 2025-10-12
 */
public interface ISpuService extends IService<Spu> {

    SpuDto findGoods(String spuId);
}
