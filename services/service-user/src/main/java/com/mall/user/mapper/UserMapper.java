package com.mall.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.dto.UserAddressDto;
import com.mall.user.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户表 Mapper 接口
 * </p>
 *
 * @author amd
 * @since 2025-10-20
 */
public interface UserMapper extends BaseMapper<User> {

    List<UserAddressDto> getUserAddress(@Param("id") String id);
}
