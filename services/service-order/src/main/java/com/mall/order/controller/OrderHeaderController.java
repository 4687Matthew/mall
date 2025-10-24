package com.mall.order.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.PageParams;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.mall.order.entity.OrderHeader;
import com.mall.order.service.IOrderHeaderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
* 订单头表
* @author : amd
* @date : 2025-10-20
*/
@Tag(name = "OrderHeaderController")
@RestController
@RequestMapping("/orderheader")
public class OrderHeaderController {

    @Resource
    private IOrderHeaderService orderheaderService;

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
    public Result<OrderHeader> getById(@PathVariable String id) {
        return Result.success(orderheaderService.getById(id));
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
    public Result<Page<OrderHeader>> pageQuery(@RequestBody PageParams<OrderHeader> pageParams) {
        OrderHeader params = pageParams.getParams();
        LambdaQueryWrapper<OrderHeader> lqw = new LambdaQueryWrapper<>();
        // TODO 添加查询条件
        return Result.success(orderheaderService.page(pageParams.getPage(), lqw));
    }

    /**
    * 新增数据
    *
    * @param orderheader 实例对象
    * @return 操作结果
    */
    @PostMapping("insert")
    @Operation(summary = "新增数据")
    @ApiOperationSupport(order = 3)
    public Result<Boolean> insert(@RequestBody OrderHeader orderheader) {
        if(orderheaderService.save(orderheader)) {
            return Result.success(true);
        }
            return Result.error(ResultCode.ERROR, "新增失败", false);
        }

    /**
    * 更新数据
    *
    * @param orderheader 实例对象
    * @return 操作结果
    */
    @PostMapping("update")
    @Operation(summary = "更新数据")
    @ApiOperationSupport(order = 4)
    public Result<Boolean> update(@RequestBody OrderHeader orderheader) {
        // 参数校验
        if(orderheader.getId() == null) {
            return Result.error(ResultCode.INVALID_REQUEST, "ID不能为空", false);
        }
        if(orderheaderService.updateById(orderheader)) {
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
        if(orderheaderService.removeById(id)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "删除失败", false);
    }
}