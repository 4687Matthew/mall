package com.mall.order.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.mall.api.order.entity.OrderRefund;
import com.mall.api.order.entity.enums.RefundStatus;
import com.mall.common.PageParams;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import com.mall.order.service.IOrderRefundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
* 
* @author : amd
* @date : 2025-11-20
*/
@Slf4j
@Tag(name = "OrderRefundController")
@RestController
@RequestMapping("/orderRefund")
public class OrderRefundController {

    @Resource
    private IOrderRefundService orderRefundService;

    /**
     * 创建退款信息
     *
     * @param orderId 主键
     * @return 实例对象
     */
    @GetMapping()
    @Operation(summary = "创建退款信息", parameters = {
            @Parameter(name = "orderId", description = "订单id", required = true, in = ParameterIn.PATH)
    })
    @ApiOperationSupport(order = 1)
    public Result<String> creatRefund(@RequestParam("orderId") String orderId) {
        return Result.success(orderRefundService.creatRefund(orderId));
    }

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
    public Result<OrderRefund> getById(@PathVariable String id) {
        return Result.success(orderRefundService.getById(id));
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
    public Result<Page<OrderRefund>> pageQuery(@RequestBody PageParams<OrderRefund> pageParams) {
        OrderRefund params = pageParams.getParams();
        LambdaQueryWrapper<OrderRefund> lqw = new LambdaQueryWrapper<>();
        // TODO 添加查询条件
        return Result.success(orderRefundService.page(pageParams.getPage(), lqw));
    }

    /**
    * 新增数据
    *
    * @param orderRefund 实例对象
    * @return 操作结果
    */
    @PostMapping("insert")
    @Operation(summary = "新增数据")
    @ApiOperationSupport(order = 3)
    public Result<Boolean> insert(@RequestBody OrderRefund orderRefund) {
        if(orderRefundService.save(orderRefund)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "新增失败", false);
    }

    /**
    * 更新数据
    *
    * @param orderRefund 实例对象
    * @return 操作结果
    */
    @PostMapping("update")
    @Operation(summary = "更新数据")
    @ApiOperationSupport(order = 4)
    public Result<Boolean> update(@RequestBody OrderRefund orderRefund) {
        // 参数校验
        if(orderRefund.getId() == null) {
            return Result.error(ResultCode.INVALID_REQUEST, "ID不能为空", false);
        }
        if(orderRefundService.updateById(orderRefund)) {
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
        if(orderRefundService.removeById(id)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "删除失败", false);
    }

    @GetMapping("exists")
    public Result<Boolean> refundExists(@RequestParam("refundId") String refundId) {
        LambdaQueryWrapper<OrderRefund> eq = new LambdaQueryWrapper<OrderRefund>()
                .eq(OrderRefund::getId, refundId)
                .eq(OrderRefund::getStatus, RefundStatus.APPLYING.getCode());
        return Result.success("成功", !orderRefundService.exists(eq));
    }

    @PostMapping("updateStatus")
    public void updateRefundStatus(@RequestBody OrderRefund dto) {
        orderRefundService.updateRefundStatus(dto);
    }
}