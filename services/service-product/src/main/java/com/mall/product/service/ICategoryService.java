package com.mall.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.product.entity.Category;
import com.mall.product.vo.CategoryVo;
import com.mall.product.vo.SubCategoryFilterVo;

import java.util.List;

/**
 * <p>
 * 商品分类表 服务类
 * </p>
 *
 * @author amd
 * @since 2025-09-25
 */
public interface ICategoryService extends IService<Category> {

    List<CategoryVo> findCategory();

    SubCategoryFilterVo findSubCategory(String id);
}
