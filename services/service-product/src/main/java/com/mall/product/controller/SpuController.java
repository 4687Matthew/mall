package com.mall.product.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.mall.common.PageParams;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import com.mall.entity.Spu;
import com.mall.product.dto.SpuDto;
import com.mall.product.service.impl.SpuServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
* SPU表（标准产品单位）
* @author : amd
* @date : 2025-10-12
*/
@Slf4j
@Tag(name = "SpuController")
@RequiredArgsConstructor
@RestController
@RequestMapping("/spu")
public class SpuController {

    private final SpuServiceImpl spuService;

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
    public Result<Spu> getById(@PathVariable String id) {
        return Result.success(spuService.getById(id));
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
    public Result<Page<Spu>> pageQuery(@RequestBody PageParams<Spu> pageParams) {
        Spu params = pageParams.getParams();
        LambdaQueryWrapper<Spu> lqw = new LambdaQueryWrapper<>();
        // TODO 添加查询条件
        return Result.success(spuService.page(pageParams.getPage(), lqw));
    }

    /**
    * 新增数据
    *
    * @param spu 实例对象
    * @return 操作结果
    */
    @PostMapping("insert")
    @Operation(summary = "新增数据")
    @ApiOperationSupport(order = 3)
    public Result<Boolean> insert(@RequestBody Spu spu) {
        if(spuService.save(spu)) {
            return Result.success(true);
        }
            return Result.error(ResultCode.ERROR, "新增失败", false);
        }

    /**
    * 更新数据
    *
    * @param spu 实例对象
    * @return 操作结果
    */
    @PostMapping("update")
    @Operation(summary = "更新数据")
    @ApiOperationSupport(order = 4)
    public Result<Boolean> update(@RequestBody Spu spu) {
        // 参数校验
        if(spu.getId() == null) {
            return Result.error(ResultCode.INVALID_REQUEST, "ID不能为空", false);
        }
        if(spuService.updateById(spu)) {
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
        if(spuService.removeById(id)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "删除失败", false);
    }

    /**
     * 通过主键删除数据
     *
     * @param spuId 主键
     * @return 是否成功
     */
    @GetMapping("goods")
    @Operation(summary = "通过SPU查询商品", parameters = {
            @Parameter(name = "spuId", description = "主键", required = true, in = ParameterIn.PATH)
    })
    @ApiOperationSupport(order = 5)
    public Result<SpuDto> findGoods(@RequestParam(value = "spuId") String spuId, @RequestParam(value = "isSeckill") Boolean isSeckill) {
        return Result.success(spuService.findGoods(spuId, isSeckill));
    }

    /**
     * 通过主键删除数据
     *
     * @param spuId 主键
     * @return 是否成功
     */
    @SaIgnore
    @GetMapping("static/goods")
    @Operation(summary = "生成商品详情静态页", parameters = {
            @Parameter(name = "spuId", description = "主键", required = true, in = ParameterIn.PATH)
    })
    @ApiOperationSupport(order = 5)
    public Result<String> productDetailHTML(@RequestParam(value = "spuId") String spuId,
                                          @RequestParam(required = false, defaultValue = "false",value = "isSeckill") Boolean isSeckill) throws IOException {
        log.info("static/goods执行");
        String path = spuService.productDetailHTML(spuId, isSeckill);
        return Result.success("静态页生成成功",path);
    }

}