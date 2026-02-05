package com.mall.pay.controller;

import com.alipay.api.AlipayApiException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.mall.common.PageParams;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import com.mall.pay.entity.OrderPay;
import com.mall.pay.service.IOrderPayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
* 订单支付记录表
* @author : amd
* @date : 2025-11-03
*/
@Slf4j
@Tag(name = "OrderPayController")
@RestController
@RequestMapping("/pay")
public class OrderPayController {

    @Resource
    private IOrderPayService orderpayService;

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
    public Result<OrderPay> getById(@PathVariable String id) {
        return Result.success(orderpayService.getById(id));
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
    public Result<Page<OrderPay>> pageQuery(@RequestBody PageParams<OrderPay> pageParams) {
        OrderPay params = pageParams.getParams();
        LambdaQueryWrapper<OrderPay> lqw = new LambdaQueryWrapper<>();
        // TODO 添加查询条件
        return Result.success(orderpayService.page(pageParams.getPage(), lqw));
    }

    /**
    * 新增数据
    *
    * @param orderpay 实例对象
    * @return 操作结果
    */
    @PostMapping("insert")
    @Operation(summary = "新增数据")
    @ApiOperationSupport(order = 3)
    public Result<Boolean> insert(@RequestBody OrderPay orderpay) {
        if(orderpayService.save(orderpay)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "新增失败", false);
    }

    /**
    * 更新数据
    *
    * @param orderpay 实例对象
    * @return 操作结果
    */
    @PostMapping("update")
    @Operation(summary = "更新数据")
    @ApiOperationSupport(order = 4)
    public Result<Boolean> update(@RequestBody OrderPay orderpay) {
        // 参数校验
        if(orderpay.getId() == null) {
            return Result.error(ResultCode.INVALID_REQUEST, "ID不能为空", false);
        }
        if(orderpayService.updateById(orderpay)) {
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
        if(orderpayService.removeById(id)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "删除失败", false);
    }

    /**
     * test
     *
     * @return 是否成功
     */
    @GetMapping("test")
    @Operation(summary = "test")
    @ApiOperationSupport(order = 6)
    public Result<Boolean> test() {
        return Result.success(orderpayService.test());
    }

    @PostMapping("/alipay")
    public String pay(@RequestBody Map<String, String> body) throws AlipayApiException, JsonProcessingException {
        return orderpayService.pay(body.get("sign"));
    }

    /**
     * 测试地址：POST <a href="http://localhost:8080/alipay/notify">...</a>
     * 支付宝沙箱/正式环境配置里把 “应用网关” 指向这个地址即可。
     */
    @PostMapping("notify")
    public String notify(HttpServletRequest httpReq) throws AlipayApiException {

        /* 1. 把支付宝 POST 过来的 KV 装进 Map（保留原值，不要 decode） */
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = httpReq.getParameterMap();
        for (String key : requestParams.keySet()) {
            String[] values = requestParams.get(key);
            params.put(key, values != null && values.length > 0 ? values[0] : "");
        }

        return orderpayService.notifyReq(params);
    }

}