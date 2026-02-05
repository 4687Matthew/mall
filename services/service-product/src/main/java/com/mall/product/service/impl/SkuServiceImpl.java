package com.mall.product.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.api.product.dto.DeductStockDTO;
import com.mall.api.search.dto.SkuDto;
import com.mall.entity.Sku;
import com.mall.exception.BizException;
import com.mall.product.mapper.SkuMapper;
import com.mall.product.service.ISkuService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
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

    @Override
    public List<DeductStockDTO> deductStockBatch(List<DeductStockDTO> list) {
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }

        // 顺序复用单锁逻辑，任意一单抛异常即触发整批回滚
        List<DeductStockDTO> result = new ArrayList<>(list.size());
        for (DeductStockDTO dto : list) {
            DeductStockDTO deducted = deductStock(dto.getId(), dto.getCount());
            result.add(deducted);
        }
        return result;
    }

    public DeductStockDTO deductStock(String id, Integer count) {
        for (int retry = 1; retry <= 3; retry++) {
            // 1. 重新读取最新数据（含 version）
            Sku sku = baseMapper.selectStockForUpdate(id);
            if (sku == null) {
                throw new BizException("商品不存在，skuId=" + id);
            }
            int available = sku.getStockNum() - sku.getSaleNum() - sku.getLockNum();
            if (available < count) {
                throw new BizException("库存不足，skuId=" + id);
            }

            // 2. CAS 更新
            int rows = baseMapper.lockStock(id, count, sku.getVersion());
            if (rows == 1) {          // 成功
                return new DeductStockDTO(id, sku.getPrice());
            }

            // 3. 失败：日志 + 自旋一次（可睡 10 ms 降低 CPU）
            if (retry < 3) {
                try { Thread.sleep(10); } catch (InterruptedException ignored) {}
            }
        }
        // 4. 3 次都失败
        throw new BizException("并发冲突，重试3次仍失败，skuId=" + id);
    }

}
