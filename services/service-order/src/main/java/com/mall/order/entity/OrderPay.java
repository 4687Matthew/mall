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
* 订单支付记录表实体
*
* @author amd
* @since 2025-10-24
*/
@Getter
@Setter
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("order_pay")
@Schema(description = "订单支付记录表")
public class OrderPay implements Serializable {

        /** 支付记录ID，主键自增 */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "支付记录ID，主键自增")
        private Long id;
            /** 订单ID */
            @Schema(description = "订单ID")
        private Long orderId;
            /** 支付金额（单位：分） */
            @Schema(description = "支付金额（单位：分）")
        private Long payAmount;
            /** 支付渠道：wechat/alipay */
            @Schema(description = "支付渠道：wechat/alipay")
        private String channel;
            /** 第三方支付流水号 */
            @Schema(description = "第三方支付流水号")
        private String tradeNo;
            /** 支付状态：1-成功，0-失败 */
            @Schema(description = "支付状态：1-成功，0-失败")
        private Boolean status;
            /** 支付时间 */
            @Schema(description = "支付时间")
        private LocalDateTime paidAt;
            /** 创建时间 */
            @Schema(description = "创建时间")
        private LocalDateTime createdAt;

/* ---------------- 非数据库字段 ---------------- */

// 如需扩展，可在此处手动添加 @TableField(exist = false)
}