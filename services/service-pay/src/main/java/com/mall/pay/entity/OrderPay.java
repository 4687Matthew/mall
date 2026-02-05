package com.mall.pay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mall.money.Money;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;

/**
* 订单支付记录表实体
*
* @author amd
* @since 2025-11-03
*/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("order_pay")
@Schema(description = "订单支付记录表")
public class OrderPay implements Serializable {

        /** 支付记录ID，主键自增 */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "支付记录ID，主键自增")
        private String id;
        /** 订单ID */
        @Schema(description = "订单ID")
        private String orderId;
        /** 支付金额（单位：分） */
        @Money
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
        private Byte status;
        /** 支付时间 */
        @Schema(description = "支付时间")
        private String paidAt;
        /** 创建时间 */
        @Schema(description = "创建时间")
        private String createdAt;

}