package com.mall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.api.search.dto.SkuDto;
import com.mall.entity.Sku;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 * 商品表 Mapper 接口
 * </p>
 *
 * @author amd
 * @since 2025-09-04
 */
@Mapper
public interface SkuMapper extends BaseMapper<Sku> {

    @Select("SELECT slot_id FROM ad_item WHERE sku_id = #{id}")
    String getAdItemTypeById(@Param("id") String id);

    SkuDto toSkuDto(@Param("id") String id);

    List<SkuDto> toSkuDtoList(@Param("ids") List<String> ids);

    @Select("SELECT id,stock_num,sale_num,lock_num,price,version FROM sku WHERE id=#{id}")
    Sku selectStockForUpdate(@Param("id") String id);

    int lockStock(@Param("id") String id, @Param("count") Integer count, @Param("version") Integer version);

}
