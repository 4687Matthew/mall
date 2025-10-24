package com.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.entity.Brand;
import com.mall.entity.Category;
import com.mall.vo.SubCategory;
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
public interface CategoryMapper extends BaseMapper<Category> {

    List<Brand> selectBrandsByCategory(@Param("id") String id);

    SubCategory selectCategoryWithParent(@Param("id") String id);
}
