package com.mall.product.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.mall.api.product.dto.DeductStockDTO;
import com.mall.api.search.dto.SkuDto;
import com.mall.common.PageParams;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import com.mall.entity.Sku;
import com.mall.product.service.ISkuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品表
 * @author : amd
 * @date : 2025-09-04
 */
@Tag(name = "SkuController")
@RestController
@RequestMapping("/sku")
public class SkuController {

    @Resource
    private ISkuService skuService;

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
    public Result<Sku> getById(@PathVariable String id) {
        return Result.success(skuService.getById(id));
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
    public Result<Page<Sku>> pageQuery(@RequestBody PageParams<Sku> pageParams) {
        Sku params = pageParams.getParams();
        LambdaQueryWrapper<Sku> lqw = new LambdaQueryWrapper<>();
        // TODO 添加查询条件
        return Result.success(skuService.page(pageParams.getPage(), lqw));
    }

    /**
     * 新增数据
     *
     * @param sku 实例对象
     * @return 操作结果
     */
    @PostMapping("insert")
    @Operation(summary = "新增数据")
    @ApiOperationSupport(order = 3)
    public Result<Boolean> insert(@RequestBody Sku sku) {
        if(skuService.save(sku)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "新增失败", false);
    }

    /**
     * 更新数据
     *
     * @param sku 实例对象
     * @return 操作结果
     */
    @PostMapping("update")
    @Operation(summary = "更新数据")
    @ApiOperationSupport(order = 4)
    public Result<Boolean> update(@RequestBody Sku sku) {
        // 参数校验
        if(sku.getId() == null) {
            return Result.error(ResultCode.INVALID_REQUEST, "ID不能为空", false);
        }
        if(skuService.updateById(sku)) {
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
        if(skuService.removeById(id)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "删除失败", false);
    }

    @GetMapping("/skuDto/{id}")
    public SkuDto getSkuDto(@PathVariable String id) {
        return skuService.toSkuDto(id);
    }

    /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    @GetMapping("aditem/{id}")
    @Operation(summary = "通过主键获取推送类型", parameters = {
            @Parameter(name = "id", description = "主键", required = true, in = ParameterIn.PATH)
    })
    @ApiOperationSupport(order = 6)
    public String getAdItemTypeById(@PathVariable String id) {
        return skuService.getAdItemTypeById(id);
    }

    @PostMapping("deductStockBatch")
    @Operation(summary = "减商品库存(出售商品)", parameters = {
            @Parameter(name = "id", description = "主键", required = true, in = ParameterIn.PATH),
            @Parameter(name = "count", description = "购买数量", required = true, in = ParameterIn.PATH)
    })
    @ApiOperationSupport(order = 6)
    private List<DeductStockDTO> deductStockBatch(@RequestBody List<DeductStockDTO> list){
        return skuService.deductStockBatch(list);
    }

}
