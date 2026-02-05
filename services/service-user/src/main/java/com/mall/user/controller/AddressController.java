package com.mall.user.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.mall.common.PageParams;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import com.mall.exception.BizException;
import com.mall.user.entity.Address;
import com.mall.user.service.IAddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
* 收货地址表
* @author : amd
* @date : 2025-10-23
*/
@Tag(name = "AddressController")
@RestController
@RequestMapping("/address")
public class AddressController {

    @Resource
    private IAddressService addressService;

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
    public Result<Address> getById(@PathVariable String id) {
        return Result.success(addressService.getById(id));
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
    public Result<Page<Address>> pageQuery(@RequestBody PageParams<Address> pageParams) {
        Address params = pageParams.getParams();
        LambdaQueryWrapper<Address> lqw = new LambdaQueryWrapper<>();
        // TODO 添加查询条件
        return Result.success(addressService.page(pageParams.getPage(), lqw));
    }

    /**
    * 新增数据
    *
    * @param address 实例对象
    * @return 操作结果
    */
    @PostMapping("insert")
    @Operation(summary = "新增数据")
    @ApiOperationSupport(order = 3)
    public Result<Boolean> insert(@RequestBody Address address) {
        String userId = StpUtil.getLoginId().toString();
        address.setUserId(userId);
        if(addressService.save(address)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "新增失败", false);
    }

    /**
    * 更新数据
    *
    * @param address 实例对象
    * @return 操作结果
    */
    @PutMapping("update")
    @Operation(summary = "更新数据")
    @ApiOperationSupport(order = 4)
    public Result<Boolean> update(@RequestBody Address address) {
        // 参数校验
        if(address.getId() == null) {
            return Result.error(ResultCode.INVALID_REQUEST, "ID不能为空", false);
        }
        if(addressService.updateById(address)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "更新失败", false);
    }

    @PutMapping("batchUpdate")
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> batchUpdate(@RequestBody List<Address> list) {
        if (CollUtil.isEmpty(list)) {
            return Result.error(ResultCode.INVALID_REQUEST, "列表不能为空", false);
        }
        for (Address address : list) {
            if (address.getId() == null) {
                throw new BizException("ID不能为空");
            }
            addressService.updateById(address);
        }
        return Result.success(true);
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
        if(addressService.removeById(id)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "删除失败", false);
    }

}