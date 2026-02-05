package com.mall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.api.product.vo.SubCategory;
import com.mall.product.entity.Brand;
import com.mall.product.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 商品分类表 Mapper 接口
 * </p>
 *
 * @author amd
 * @since 2025-09-25
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    List<Brand> selectBrandsByCategory(@Param("id") String id);

    SubCategory selectCategoryWithParent(@Param("id") String id);
}
