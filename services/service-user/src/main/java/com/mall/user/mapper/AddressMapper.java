package com.mall.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.user.entity.Address;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 收货地址表 Mapper 接口
 * </p>
 *
 * @author amd
 * @since 2025-10-20
 */
@Mapper
public interface AddressMapper extends BaseMapper<Address> {

}
