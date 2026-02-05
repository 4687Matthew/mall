package com.mall.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* 订单收货地址快照表实体
*
* @author amd
* @since 2025-10-29
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("order_address")
@Schema(description = "订单收货地址快照表")
public class OrderAddress implements Serializable {

        /** 订单ID，主键 */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "订单ID，主键")
        private String orderId;
        /** 用户ID（冗余，方便查） */
        @Schema(description = "用户ID（冗余，方便查）")
        private String userId;
        /** 收货人姓名 */
        @Schema(description = "收货人姓名")
        private String nickname;
        /** 收货人手机号 */
        @Schema(description = "收货人手机号")
        private String mobile;
        /** 详细地址（门牌号） */
        @Schema(description = "详细地址（门牌号）")
        private String detail;
        /** 行政区划码（GB/T 2260） */
        @Schema(description = "行政区划码（GB/T 2260）")
        private String code;
        /** 创建时间 */
        @Schema(description = "创建时间")
        private LocalDateTime createdAt;

        public OrderAddress(String nickname,String mobile,String detail){
                this.nickname=nickname;
                this.mobile=mobile;
                this.detail=detail;
        }

/* ---------------- 非数据库字段 ---------------- */

// 如需扩展，可在此处手动添加 @TableField(exist = false)
}