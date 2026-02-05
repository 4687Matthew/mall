package com.mall.api.user.feign.fallback;

import com.mall.api.user.dto.UserAddressDto;
import com.mall.api.user.feign.UserFeignClient;
import com.mall.common.Result;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserFeignClientFallback implements UserFeignClient {
    @Override
    public Result<List<UserAddressDto>> getUserAddress() {
        return null;
    }
}
