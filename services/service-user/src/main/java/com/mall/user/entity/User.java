package com.mall.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
* 用户表实体
*
* @author amd
* @since 2025-10-23
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("user")
@Schema(description = "用户表")
public class User implements Serializable {

        /**  */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "")
        private String id;
        /** 账号 */
        @Schema(description = "账号")
        private String account;
        /** bcrypt 密文 */
        @Schema(description = "bcrypt 密文")
        private String password;
        /** 掩码 */
        @Schema(hidden = true)
        private String slat ;
        /** 手机号 */
        @Schema(description = "手机号")
        private String mobile;
        /**  */
        @Schema(description = "")
        private String email;
        /**  */
        @Schema(description = "")
        private String nickname;
        /**  */
        @Schema(description = "")
        private String avatar;
        /**  */
        @Schema(description = "")
        private LocalDate birthday;
        /** 0-未知 1-男 2-女 */
        @Schema(description = "0-未知 1-男 2-女")
        private Boolean gender;
        /** 1-正常 0-禁用 */
        @Schema(description = "1-正常 0-禁用")
        private Boolean status;
        /**  */
        @Schema(description = "")
        private String registerIp;
        /**  */
        @Schema(description = "")
        private LocalDateTime lastLoginAt;
        /**  */
        @Schema(description = "")
        private LocalDateTime createdAt;
        /**  */
        @Schema(description = "")
        private LocalDateTime updatedAt;

/* ---------------- 非数据库字段 ---------------- */

// 如需扩展，可在此处手动添加 @TableField(exist = false)
}