package com.mall.system;

import com.mall.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
@EqualsAndHashCode(callSuper=false)
public class SysUser extends BaseEntity {
    /** 账号 */
    @Schema(title = "用户名", description = "登录账号")
    private String username ;
    /** 密码 */
    @Schema(description = "密码")
    private String password ;
    /** 掩码 */
    @Schema(hidden = true)
    private String slat ;
    /** 性别;0男1女2未知 */
    @Schema(title = "性别", description = "0男1女2未知")
    private String sex ;
    /** 昵称 */
    @Schema(description = "昵称")
    private String nickname ;
    /** 电话 */
    @Schema(description = "电话")
    private String phone ;
    /** 邮箱 */
    @Schema(description = "邮箱")
    private String email ;
    /** 头像 */
    @Schema(description = "头像")
    private String avatar ;
    /** 地址 */
    @Schema(description = "地址")
    private String address ;
    /* 微信小程序标识 */
    @Schema(description = "微信小程序标识")
    private String openid ;

}
