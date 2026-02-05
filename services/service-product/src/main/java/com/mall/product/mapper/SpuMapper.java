package com.mall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.api.product.vo.SubCategory;
import com.mall.product.entity.Brand;
import com.mall.entity.Spu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 * SPU表（标准产品单位） Mapper 接口
 * </p>
 *
 * @author amd
 * @since 2025-10-12
 */
@Mapper
public interface SpuMapper extends BaseMapper<Spu> {

    SubCategory selectSubCategory(@Param("categoryId") String categoryId);

    @Select("SELECT * FROM brand WHERE id = #{brandId}")
    Brand selectBrand(@Param("brandId") String brandId);
}
