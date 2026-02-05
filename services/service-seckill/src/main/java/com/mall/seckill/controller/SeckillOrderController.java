package com.mall.seckill.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.mall.common.PageParams;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import com.mall.seckill.entity.SeckillOrder;
import com.mall.seckill.service.ISeckillOrderService;
import com.mall.seckill.vo.OrderResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
* 秒杀订单表
* @author : amd
* @date : 2025-11-26
*/
@Tag(name = "SeckillOrderController")
@RestController
@RequestMapping("/seckillOrder")
public class SeckillOrderController {

    @Resource
    private ISeckillOrderService seckillOrderService;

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
    public Result<SeckillOrder> getById(@PathVariable String id) {
        return Result.success(seckillOrderService.getById(id));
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
    public Result<Page<SeckillOrder>> pageQuery(@RequestBody PageParams<SeckillOrder> pageParams) {
        SeckillOrder params = pageParams.getParams();
        LambdaQueryWrapper<SeckillOrder> lqw = new LambdaQueryWrapper<>();
        // TODO 添加查询条件
        return Result.success(seckillOrderService.page(pageParams.getPage(), lqw));
    }

    /**
    * 新增数据
    *
    * @param seckillorder 实例对象
    * @return 操作结果
    */
    @PostMapping("insert")
    @Operation(summary = "新增数据")
    @ApiOperationSupport(order = 3)
    public Result<Boolean> insert(@RequestBody SeckillOrder seckillorder) {
        if(seckillOrderService.save(seckillorder)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "新增失败", false);
    }

    /**
    * 更新数据
    *
    * @param seckillorder 实例对象
    * @return 操作结果
    */
    @PostMapping("update")
    @Operation(summary = "更新数据")
    @ApiOperationSupport(order = 4)
    public Result<Boolean> update(@RequestBody SeckillOrder seckillorder) {
        // 参数校验
        if(seckillorder.getId() == null) {
            return Result.error(ResultCode.INVALID_REQUEST, "ID不能为空", false);
        }
        if(seckillOrderService.updateById(seckillorder)) {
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
        if(seckillOrderService.removeById(id)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "删除失败", false);
    }

    /**
     * 创建订单
     *
     * @return 是否成功
     */
    @GetMapping("create")
    @Operation(summary = "创建订单")
    @ApiOperationSupport(order = 5)
    public Result<OrderResult> createOrder(@RequestParam("skuId") String skuId,@RequestParam(value = "num",required = false) Integer num) {
        return Result.success(seckillOrderService.creatOrder(skuId,num));
    }

    /**
     * 提交订单
     *
     * @return 是否成功
     */
    @GetMapping("submitOrder")
    @Operation(summary = "提交订单")
    @ApiOperationSupport(order = 6)
    public Result<OrderResult> submitOrder(@RequestParam("skuId") String skuId,@RequestParam("num") Integer num) {
        return Result.success();
    }


}