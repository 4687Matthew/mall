package com.mall.api.user.feign;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.mall.api.user.dto.UserAddressDto;
import com.mall.api.user.feign.fallback.UserFeignClientFallback;
import com.mall.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "service-user", fallback = UserFeignClientFallback.class)
public interface UserFeignClient {

    /**
     * 通过ID查询单条数据
     *
     * @return 实例对象
     */
    @GetMapping("user/address")
    @Operation(summary = "通过用户ID查询该用户收货物地址", parameters = {
            @Parameter(name = "id", description = "主键", required = true, in = ParameterIn.PATH)
    })
    @ApiOperationSupport(order = 1)
    Result<List<UserAddressDto>> getUserAddress();

}
