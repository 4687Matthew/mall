package com.mall.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.api.user.dto.UserAddressDto;
import com.mall.user.entity.User;
import com.mall.user.mapper.UserMapper;
import com.mall.user.service.IUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author amd
 * @since 2025-10-20
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Override
    public List<UserAddressDto> getUserAddress() {
        log.info("User 读取 token = {}", StpUtil.getTokenValue());
        log.info("User 反查 id   = {}", StpUtil.getLoginIdDefaultNull());
        String loginId = StpUtil.getLoginId().toString();
        return baseMapper.getUserAddress(loginId);
    }
}
