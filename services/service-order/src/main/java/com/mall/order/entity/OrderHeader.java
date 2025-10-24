package com.mall.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* 订单头表实体
*
* @author amd
* @since 2025-10-20
*/
@Getter
@Setter
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("order_header")
@Schema(description = "订单头表")
public class OrderHeader implements Serializable {

        /** 订单ID，主键自增 */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "订单ID，主键自增")
        private Long id;
        /** 订单编号 */
        @Schema(description = "订单编号")
        private String orderNo;
        /** 用户ID */
        @Schema(description = "用户ID")
        private Long userId;
        /** 订单总金额（单位：分） */
        @Schema(description = "订单总金额（单位：分）")
        private Long totalAmount;
        /** 实付金额（单位：分） */
        @Schema(description = "实付金额（单位：分）")
        private Long payAmount;
        /** 运费金额（单位：分） */
        @Schema(description = "运费金额（单位：分）")
        private Long freightAmount;
        /** 支付方式：1-在线支付，2-货到付款 */
        @Schema(description = "支付方式：1-在线支付，2-货到付款")
        private Boolean payType;
        /** 订单状态：1-待付款，2-待发货，3-已发货，4-已完成，5-已取消 */
        @Schema(description = "订单状态：1-待付款，2-待发货，3-已发货，4-已完成，5-已取消")
        private Boolean status;
        /** 发货时间 */
        @Schema(description = "发货时间")
        private LocalDateTime deliveryTime;
        /** 确认收货时间 */
        @Schema(description = "确认收货时间")
        private LocalDateTime receiveTime;
        /** 订单关闭时间 */
        @Schema(description = "订单关闭时间")
        private LocalDateTime closeTime;
        /** 创建时间 */
        @Schema(description = "创建时间")
        private LocalDateTime createdAt;
        /** 更新时间 */
        @Schema(description = "更新时间")
        private LocalDateTime updatedAt;

/* ---------------- 非数据库字段 ---------------- */

// 如需扩展，可在此处手动添加 @TableField(exist = false)
}