package com.mall.product.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.api.common.vo.SalePropertyVo;
import com.mall.api.product.vo.SubCategory;
import com.mall.api.search.feign.SearchFeignClient;
import com.mall.api.search.model.SkuEs;
import com.mall.common.Result;
import com.mall.product.entity.Brand;
import com.mall.entity.Spu;
import com.mall.product.dto.SpuDto;
import com.mall.product.mapper.SpuMapper;
import com.mall.product.service.ISpuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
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
@Slf4j
@Service
@RequiredArgsConstructor
public class SpuServiceImpl extends ServiceImpl<SpuMapper, Spu> implements ISpuService {

    private final SearchFeignClient SearchFeignClient;

    private final TemplateEngine templateEngine;

    @Value("${file.upload.path}")
    private String path;

    @Override
    public SpuDto findGoods(String spuId,Boolean isSeckill) {
        log.warn(">>> findGoods spuId={}", spuId);
        Spu spu = baseMapper.selectById(spuId);
        Result<Map<String, Object>> searched;
        if(isSeckill) {
            searched = SearchFeignClient.seckillGoodSearch(Map.of("spuId", spuId));
        } else {
            searched = SearchFeignClient.skuSearch(Map.of("spuId", spuId));
        }
        log.info(">>> 远程调用结束");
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

    @Override
    public String productDetailHTML(String spuId, Boolean isSeckill) throws IOException {
        // 1. 查询商品
        SpuDto spuDto = findGoods(spuId,isSeckill);

        // 2. 放入上下文
        Context context = new Context();
        context.setVariables(Map.of("goods", spuDto));

        // 3. 指定文件生成后存储路径 && 自动关闭资源
        File file = new File(path, spuId + ".html");
        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8))) {
            templateEngine.process("Detail", context, writer);
        }
        return file.getAbsolutePath();
    }
}
