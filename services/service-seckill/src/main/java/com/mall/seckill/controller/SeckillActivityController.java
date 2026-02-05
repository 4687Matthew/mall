package com.mall.seckill.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.mall.common.PageParams;
import com.mall.common.Result;
import com.mall.common.ResultCode;
import com.mall.seckill.entity.SeckillActivity;
import com.mall.seckill.service.ISeckillActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
* 秒杀活动表
* @author : amd
* @date : 2025-11-26
*/
@Tag(name = "SeckillActivityController")
@RestController
@RequestMapping("/activity")
public class SeckillActivityController {

    @Resource
    private ISeckillActivityService seckillActivityService;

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
    public Result<SeckillActivity> getById(@PathVariable String id) {
        return Result.success(seckillActivityService.getById(id));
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
    public Result<Page<SeckillActivity>> pageQuery(@RequestBody PageParams<SeckillActivity> pageParams) {
        SeckillActivity params = pageParams.getParams();
        LambdaQueryWrapper<SeckillActivity> lqw = new LambdaQueryWrapper<>();
        // TODO 添加查询条件
        return Result.success(seckillActivityService.page(pageParams.getPage(), lqw));
    }

    @GetMapping("list")
    @Operation(summary="即将开始的秒杀活动列表（最多5条）")
    @ApiOperationSupport(order = 2)
    public Result<List<SeckillActivity>> listSoon(){
        List<SeckillActivity> list = seckillActivityService.lambdaQuery()
                .gt(SeckillActivity::getEndTime, LocalDateTime.now()) // 未结束
                .orderByAsc(SeckillActivity::getStartTime)          // 最早开始
                .last("LIMIT 5")                                    // 取前 5
                .list();
        return Result.success(list);
    }

    /**
    * 新增数据
    *
    * @param seckillactivity 实例对象
    * @return 操作结果
    */
    @PostMapping("insert")
    @Operation(summary = "新增数据")
    @ApiOperationSupport(order = 3)
    public Result<Boolean> insert(@RequestBody SeckillActivity seckillactivity) {
        if(seckillActivityService.save(seckillactivity)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "新增失败", false);
    }

    /**
    * 更新数据
    *
    * @param seckillactivity 实例对象
    * @return 操作结果
    */
    @PostMapping("update")
    @Operation(summary = "更新数据")
    @ApiOperationSupport(order = 4)
    public Result<Boolean> update(@RequestBody SeckillActivity seckillactivity) {
        // 参数校验
        if(seckillactivity.getId() == null) {
            return Result.error(ResultCode.INVALID_REQUEST, "ID不能为空", false);
        }
        if(seckillActivityService.updateById(seckillactivity)) {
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
        if(seckillActivityService.removeById(id)) {
            return Result.success(true);
        }
        return Result.error(ResultCode.ERROR, "删除失败", false);
    }
}