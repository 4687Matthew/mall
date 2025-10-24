package com.mall.dto;

import lombok.Data;

@Data
public class UserAddressDto {

    private String id;                    // 地址唯一标识
    private String nickname;                   // 收货人姓名
    private String mobile;                 // 联系方式（手机号）
    private String name;                   //地址名称
    private String path;                   // 省市区地址（包含空格）
    private String detail;                       // 详细地址
    private Integer isDefault;                     // 是否为默认地址（0-默认，其他-非默认）

}
