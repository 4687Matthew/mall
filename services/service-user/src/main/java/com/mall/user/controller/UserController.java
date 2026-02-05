package com.mall.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.mall.annotation.LogCollect;
import com.mall.api.user.dto.UserAddressDto;
import com.mall.common.PageParams;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import com.mall.user.entity.User;
import com.mall.user.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
* 用户表
* @author : amd
* @date : 2025-10-23
*/
@Slf4j
@Tag(name = "UserController")
@RestController
@RequestMapping("user")
public class UserController {

    @Resource
    private IUserService userService;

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
    public Result<User> getById(@PathVariable String id) {
        return Result.success(userService.getById(id));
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
    @LogCollect("分页查询")
    public Result<Page<User>> pageQuery(@RequestBody PageParams<User> pageParams) {
        User params = pageParams.getParams();
        LambdaQueryWrapper<User> lqw = new LambdaQueryWrapper<>();
        // TODO 添加查询条件
        return Result.success(userService.page(pageParams.getPage(), lqw));
    }

    /**
    * 新增数据
    *
    * @param user 实例对象
    * @return 操作结果
    */
    @PostMapping("insert")
    @Operation(summary = "新增数据")
    @ApiOperationSupport(order = 3)
    public Result<Boolean> insert(@RequestBody User user) {
        if(userService.save(user)) {
            return Result.success(true);
        }
            return Result.error(ResultCode.ERROR, "新增失败", false);
        }

    /**
    * 更新数据
    *
    * @param user 实例对象
    * @return 操作结果
    */
    @PostMapping("update")
    @Operation(summary = "更新数据")
    @ApiOperationSupport(order = 4)
    public Result<Boolean> update(@RequestBody User user) {
        // 参数校验
        if(user.getId() == null) {
            return Result.error(ResultCode.INVALID_REQUEST, "ID不能为空", false);
        }
        if(userService.updateById(user)) {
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
        if(userService.removeById(id)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "删除失败", false);
    }

    /**
     * 通过ID查询单条数据
     *
     * @return 实例对象
     */
    @GetMapping("address")
    @Operation(summary = "通过用户ID查询该用户收货物地址", parameters = {
            @Parameter(name = "id", description = "主键", required = true, in = ParameterIn.PATH)
    })
    @ApiOperationSupport(order = 1)
    public Result<List<UserAddressDto>> getUserAddress() {
        log.warn("getUserAddress start");
        return Result.success(userService.getUserAddress());
    }

}