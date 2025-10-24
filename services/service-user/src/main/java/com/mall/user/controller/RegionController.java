package com.mall.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.core.util.StrUtil;
import com.mall.common.PageParams;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import com.mall.user.entity.Region;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.mall.user.service.IRegionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
* 
* @author : amd
* @date : 2025-10-23
*/
@Tag(name = "RegionController")
@RestController
@RequestMapping("/region")
public class RegionController {

    @Resource
    private IRegionService regionService;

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
    public Result<Region> getById(@PathVariable String id) {
        return Result.success(regionService.getById(id));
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
    public Result<Page<Region>> pageQuery(@RequestBody PageParams<Region> pageParams) {
        Region params = pageParams.getParams();
        LambdaQueryWrapper<Region> lqw = new LambdaQueryWrapper<>();
        // TODO 添加查询条件
        return Result.success(regionService.page(pageParams.getPage(), lqw));
    }

    /**
    * 新增数据
    *
    * @param region 实例对象
    * @return 操作结果
    */
    @PostMapping("insert")
    @Operation(summary = "新增数据")
    @ApiOperationSupport(order = 3)
    public Result<Boolean> insert(@RequestBody Region region) {
        if(regionService.save(region)) {
            return Result.success(true);
        }
            return Result.error(ResultCode.ERROR, "新增失败", false);
        }

    /**
    * 更新数据
    *
    * @param region 实例对象
    * @return 操作结果
    */
    @PostMapping("update")
    @Operation(summary = "更新数据")
    @ApiOperationSupport(order = 4)
    public Result<Boolean> update(@RequestBody Region region) {
        // 参数校验
        if(region.getCode() == null) {
            return Result.error(ResultCode.INVALID_REQUEST, "ID不能为空", false);
        }
        if(regionService.updateById(region)) {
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
        if(regionService.removeById(id)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "删除失败", false);
    }

    /**
     * 通过主键删除数据
     *
     * @param Params 主键
     * @return 是否成功
     */
    @PostMapping("find")
    @Operation(summary = "省市县查询", parameters = {
            @Parameter(name = "Params", description = "主键", required = true, in = ParameterIn.PATH)
    })
    @ApiOperationSupport(order = 6)
    public Result<List<Region>> find(@RequestBody Region Params) {
        LambdaQueryWrapper<Region> lqw = new LambdaQueryWrapper<>();
        // TODO 添加查询条件
        lqw.eq(Params.getLevel() != null, Region::getLevel, Params.getLevel());
        lqw.eq(StrUtil.isNotBlank(Params.getParentCode()), Region::getParentCode, Params.getParentCode());
        return Result.success(regionService.list(lqw));
    }

}