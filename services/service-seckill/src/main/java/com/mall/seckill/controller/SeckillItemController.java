package com.mall.seckill.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.mall.api.search.model.SeckillGood;
import com.mall.common.PageParams;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import com.mall.seckill.entity.SeckillItem;
import com.mall.seckill.service.ISeckillItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
* 秒杀商品项表
* @author : amd
* @date : 2025-11-26
*/
@Tag(name = "SeckillItemController")
@RestController
@RequestMapping("/seckillItem")
public class SeckillItemController {

    @Resource
    private ISeckillItemService seckillItemService;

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
    public Result<SeckillItem> getById(@PathVariable String id) {
        return Result.success(seckillItemService.getById(id));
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
    public Result<Page<SeckillItem>> pageQuery(@RequestBody PageParams<SeckillItem> pageParams) {
        SeckillItem params = pageParams.getParams();
        LambdaQueryWrapper<SeckillItem> lqw = new LambdaQueryWrapper<>();
        // TODO 添加查询条件
        return Result.success(seckillItemService.page(pageParams.getPage(), lqw));
    }

    /**
    * 新增数据
    *
    * @param seckillitem 实例对象
    * @return 操作结果
    */
    @PostMapping("insert")
    @Operation(summary = "新增数据")
    @ApiOperationSupport(order = 3)
    public Result<Boolean> insert(@RequestBody SeckillItem seckillitem) {
        if(seckillItemService.save(seckillitem)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "新增失败", false);
    }

    /**
    * 更新数据
    *
    * @param seckillitem 实例对象
    * @return 操作结果
    */
    @PostMapping("update")
    @Operation(summary = "更新数据")
    @ApiOperationSupport(order = 4)
    public Result<Boolean> update(@RequestBody SeckillItem seckillitem) {
        // 参数校验
        if(seckillitem.getId() == null) {
            return Result.error(ResultCode.INVALID_REQUEST, "ID不能为空", false);
        }
        if(seckillItemService.updateById(seckillitem)) {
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
        if(seckillItemService.removeById(id)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "删除失败", false);
    }

    /**
     * 批量导入es
     *
     * @return 是否成功
     */
    @GetMapping("addEs")
    @Operation(summary = "批量导入es")
    @ApiOperationSupport(order = 6)
    public Result<Void> addEs() {
        seckillItemService.addEs();
        return Result.success();
    }

    @GetMapping("/seckillGood/{skuId}")
    public Result<SeckillGood> getseckillGood(@PathVariable String skuId) {
        return Result.success(seckillItemService.getseckillGood(skuId));
    }

}