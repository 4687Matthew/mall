package com.mall.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* 收货地址表实体
*
* @author amd
* @since 2025-10-23
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("address")
@Schema(description = "收货地址表")
public class Address implements Serializable {

        /** 地址ID，主键自增 */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "地址ID，主键自增")
        private String id;
        /** 用户ID */
        @Schema(description = "用户ID")
        private String userId;
        private String code;
        /** 昵称 */
        @Schema(description = "昵称")
        private String nickname;
        /** 手机号 */
        @Schema(description = "手机号")
        private String mobile;
        /** 详细地址 */
        @Schema(description = "详细地址")
        private String detail;
        /** 地址标签 */
        @Schema(description = "地址标签")
        private String addressTags;
        /** 是否默认地址：1-是，0-否 */
        @Schema(description = "是否默认地址：1-是，0-否")
        private Boolean isDefault;
        /** 创建时间 */
        @Schema(description = "创建时间")
        private LocalDateTime createdAt;
        /** 更新时间 */
        @Schema(description = "更新时间")
        private LocalDateTime updatedAt;

/* ---------------- 非数据库字段 ---------------- */

// 如需扩展，可在此处手动添加 @TableField(exist = false)
}