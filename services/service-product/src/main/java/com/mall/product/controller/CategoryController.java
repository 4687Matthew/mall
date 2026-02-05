package com.mall.product.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.mall.common.PageParams;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import com.mall.product.entity.Category;
import com.mall.product.service.ICategoryService;
import com.mall.product.vo.CategoryVo;
import com.mall.product.vo.SubCategoryFilterVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
* 商品分类表
* @author : amd
* @date : 2025-09-25
*/
@Tag(name = "CategoryController")
@RestController
@RequestMapping("/category")
public class CategoryController {

    @Resource
    private ICategoryService categoryService;

    /**
    * 通过ID查询单条数据
    *
    * @param id 主键
    * @return 实例对象
    */
    @GetMapping("{id}")
    @Operation(summary = "通过ID查询单条数据", parameters = {
        @Parameter(name = "id", description = "主键", required = true, in = ParameterIn.PATH)
    })
    @ApiOperationSupport(order = 1)
    public Result<Category> getById(@PathVariable String id) {
        return Result.success(categoryService.getById(id));
    }

    /**
    * 分页查询
    *
    * @param pageParams 分页参数和查询条件
    * @return 查询结果
    */
    @PostMapping("page")
    @Operation(summary = "分页查询")
    @ApiOperationSupport(order = 2)
    public Result<Page<Category>> pageQuery(@RequestBody PageParams<Category> pageParams) {
        Category params = pageParams.getParams();
        LambdaQueryWrapper<Category> lqw = new LambdaQueryWrapper<>();
        // TODO 添加查询条件
        return Result.success(categoryService.page(pageParams.getPage(), lqw));
    }

    /**
    * 新增数据
    *
    * @param category 实例对象
    * @return 操作结果
    */
    @PostMapping("insert")
    @Operation(summary = "新增数据")
    @ApiOperationSupport(order = 3)
    public Result<Boolean> insert(@RequestBody Category category) {
        if(categoryService.save(category)) {
            return Result.success(true);
        }
            return Result.error(ResultCode.ERROR, "新增失败", false);
        }

    /**
    * 更新数据
    *
    * @param category 实例对象
    * @return 操作结果
    */
    @PostMapping("update")
    @Operation(summary = "更新数据")
    @ApiOperationSupport(order = 4)
    public Result<Boolean> update(@RequestBody Category category) {
        // 参数校验
        if(category.getId() == null) {
            return Result.error(ResultCode.INVALID_REQUEST, "ID不能为空", false);
        }
        if(categoryService.updateById(category)) {
            return Result.success(true);
        }
            return Result.error(ResultCode.ERROR, "更新失败", false);
        }

    /**
    * 通过主键删除数据
    *
    * @param id 主键
    * @return 是否成功
    */
    @GetMapping("delete/{id}")
    @Operation(summary = "通过主键删除数据", parameters = {
    @Parameter(name = "id", description = "主键", required = true, in = ParameterIn.PATH)
    })
    @ApiOperationSupport(order = 5)
    public Result<Boolean> deleteById(@PathVariable String id) {
        if(categoryService.removeById(id)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "删除失败", false);
    }

    /**
     * 获取所有分类，一级 二级 及对应推荐商品
     *
     * @return 是否成功
     */
    @GetMapping("head")
    @Operation(summary = "获取所有分类，一级 二级 及对应推荐商品")
    @ApiOperationSupport(order = 6)
    public Result<List<CategoryVo>> findCategory(){
        return Result.success(categoryService.findCategory());
    }

    /**
     *  二级类目中的筛选条件
     *
     * @return 是否成功
     */
    @GetMapping("sub/filter")
    @Operation(summary = "二级类目中的筛选条件")
    @ApiOperationSupport(order = 7)
    public Result<SubCategoryFilterVo> findSubCategory(@RequestParam("id") String id){
        return Result.success(categoryService.findSubCategory(id));
    }



}