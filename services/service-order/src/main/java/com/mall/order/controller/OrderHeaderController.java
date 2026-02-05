package com.mall.order.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.mall.api.order.entity.OrderHeader;
import com.mall.common.PageParams;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import com.mall.order.dto.submitOrderDto;
import com.mall.order.entity.OrderAddress;
import com.mall.order.entity.OrderItem;
import com.mall.order.service.IOrderHeaderService;
import com.mall.order.vo.OrderDetail;
import com.mall.order.vo.OrderResult;
import com.mall.order.vo.OrderSummary;
import com.mall.util.Signature;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.seata.spring.annotation.GlobalTransactional;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
* 订单头表
* @author : amd
* @date : 2025-10-20
*/
@Slf4j
@AllArgsConstructor
@Tag(name = "OrderHeaderController")
@RestController
@RequestMapping("/orderheader")
public class OrderHeaderController {

    @Resource
    private IOrderHeaderService orderheaderService;

    private final Signature signature;

    /**
    * 通过ID查询单条数据
    *
    * @param id 主键
    * @return 实例对象
    */
    @GetMapping("security/{id}")
    @Operation(summary = "通过ID查询单条数据", parameters = {
        @Parameter(name = "id", description = "主键", required = true, in = ParameterIn.PATH)
    })
    @ApiOperationSupport(order = 1)
    public Result<String> getSecurityById(@PathVariable String id) {
        return Result.success(signature.encryptAndSign(orderheaderService.getById(id)));
    }

    /**
     * 通过ID查询单条数据
     */
    @GetMapping("{id}")
    @Operation(summary = "通过ID查询单条数据")
    @ApiOperationSupport(order = 1)
    public Result<OrderDetail> getById(@PathVariable String id,
                                       @RequestParam(value = "view",
                                               defaultValue = "simple") String view) {
        // 1. 主表
        OrderHeader orderHeader = orderheaderService.getById(id);
        if (orderHeader == null) {
            return Result.error(ResultCode.ERROR,"订单不存在");
        }

        if(view.equals("simple")){
            OrderDetail detail = OrderDetail.builder()
                    .id(orderHeader.getId())
                    .payMoney(orderHeader.getPayAmount())
                    .postFee(0L)
                    .orderState(orderHeader.getStatus())
                    .createTime(orderHeader.getCreatedTime())
                    .build();
            return Result.success(detail);
        }

        // 2. 订单项（复用已有工具）
        Map<String, List<OrderItem>> itemMap =
                orderheaderService.getItemMapByOrderIds(List.of(orderHeader.getId()));

        OrderSummary orderSummary = orderheaderService.buildOrderSummary(itemMap.getOrDefault(orderHeader.getId(), Collections.emptyList()));

        OrderAddress orderAddress = orderheaderService.getOrderAddress(orderHeader.getId());

        OrderDetail detail = OrderDetail.builder()
                .id(orderHeader.getId())
                .payMoney(orderHeader.getPayAmount())
                .postFee(0L)
                .orderState(orderHeader.getStatus())
                .createTime(orderHeader.getCreatedTime())
                .skus(itemMap.getOrDefault(orderHeader.getId(), Collections.emptyList()))
                .summary(orderSummary)
                .orderAddress(orderAddress)
                .build();

        return Result.success(detail);
    }

    /**
     * 分页查询订单（含订单项）—— 基于新的 getItemMapByOrderIds
     */
    @PostMapping("/page")
    @Operation(summary = "分页查询")
    public Result<Page<OrderDetail>> pageQuery(@RequestBody PageParams<OrderHeader> pageParams) {
        OrderHeader params = pageParams.getParams();
        String loginId = StpUtil.getLoginId().toString();

        // 1. 查订单头
        LambdaQueryWrapper<OrderHeader> lqw = new LambdaQueryWrapper<>();
        lqw.eq(params.getStatus() != null && params.getStatus() != 0,
                        OrderHeader::getStatus, params.getStatus())
                .eq(OrderHeader::getUserId,loginId)
                .orderByDesc(OrderHeader::getCreatedTime);

        Page<OrderHeader> headerPage = orderheaderService.page(pageParams.getPage(), lqw);
        List<OrderHeader> records = headerPage.getRecords();
        if (CollUtil.isEmpty(records)) {
            return Result.success(new Page<>(pageParams.getPageNo(), pageParams.getPageSize()));
        }

        // 2. 一次性查所有订单项（新的工具方法）
        List<String> orderIds = records.stream()
                .map(OrderHeader::getId)
                .toList();
        Map<String, List<OrderItem>> itemMap = orderheaderService.getItemMapByOrderIds(orderIds);

        // 3. 组装 OrderDetail
        List<OrderDetail> detailList = records.stream()
                .map(h -> OrderDetail.builder()
                        .id(h.getId())
                        .payMoney(h.getPayAmount())
                        .postFee(0L)                       // 示例运费
                        .orderState(h.getStatus())
                        .createTime(h.getCreatedTime())
                        .skus(itemMap.getOrDefault(h.getId(), Collections.emptyList()))
                        .build())
                .toList();

        // 4. 构造 Page 返回
        Page<OrderDetail> detailPage = new Page<>(headerPage.getCurrent(), headerPage.getSize());
        detailPage.setRecords(detailList);
        detailPage.setTotal(headerPage.getTotal());
        return Result.success(detailPage);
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

    /**
     * 创建订单
     *
     * @return 是否成功
     */
    @GetMapping("create")
    @Operation(summary = "创建订单", parameters = {
            @Parameter(name = "userName", description = "主键", required = true, in = ParameterIn.PATH)
    })
    @ApiOperationSupport(order = 5)
    public Result<OrderResult> createOrder() {
        return Result.success(orderheaderService.creatOrder());
    }

    /**
     * 创建订单
     *
     * @param params 主键
     * @return 是否成功
     */
    @GlobalTransactional
    @PostMapping("submitOrder")
    @Operation(summary = "提交订单", parameters = {
            @Parameter(name = "userName", description = "主键", required = true, in = ParameterIn.PATH)
    })
    @ApiOperationSupport(order = 5)
    public Result<String> submitOrder(@RequestBody submitOrderDto params) {
        return Result.success(orderheaderService.submitOrder(params));
    }

    @PostMapping("updateStatus")
    public void updateOrderStatus(@RequestBody OrderHeader orderHeader){
        orderheaderService.updateRefundStatus(orderHeader);
    }

}