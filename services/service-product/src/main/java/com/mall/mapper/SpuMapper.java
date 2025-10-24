package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.entity.Brand;
import com.mall.entity.Spu;
import com.mall.vo.SubCategory;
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
public interface SpuMapper extends BaseMapper<Spu> {

    SubCategory selectSubCategory(@Param("categoryId") String categoryId);

    @Select("SELECT * FROM brand WHERE id = #{brandId}")
    Brand selectBrand(@Param("brandId") String brandId);
}
