package com.mall.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.api.user.dto.UserAddressDto;
import com.mall.user.entity.User;

import java.util.List;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author amd
 * @since 2025-10-20
 */
public interface IUserService extends IService<User> {

    List<UserAddressDto> getUserAddress();
}
