package com.mall.api.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mall.money.Money;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* 订单头表实体
*
* @author amd
* @since 2025-10-20
*/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("order_header")
@Schema(description = "订单头表")
public class OrderHeader implements Serializable {

        /** 订单ID，主键自增 */
        @TableId(value = "id", type = IdType.ASSIGN_ID)
        @Schema(title = "订单ID，主键自增")
        private String id;
        /** 订单编号 */
        @Schema(description = "订单编号")
        private String orderNo;
        /** 用户ID */
        @Schema(description = "用户ID")
        private String userId;
        /** 订单总金额（单位：分） */
        @Money
        @Schema(description = "订单总金额（单位：分）")
        private Long totalAmount;
        /** 实付金额（单位：分） */
        @Money
        @Schema(description = "实付金额（单位：分）")
        private Long payAmount;
        /** 运费金额（单位：分） */
        @Money
        @Schema(description = "运费金额（单位：分）")
        private Long freightAmount;
        /** 支付方式：1-在线支付，2-货到付款 */
        @Schema(description = "支付方式：1-在线支付，2-货到付款")
        private Byte payType;
        /** 订单状态：0-全部订单,1-待付款,2-待发货,3-待收货,4-待评价,5-已完成,6-已取消 */
        @Schema(description = "订单状态：0-全部订单,1-待付款,2-待发货,3-待收货,4-待评价,5-已完成,6-已取消")
        private Byte status;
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
        private LocalDateTime createdTime;
        /** 更新时间 */
        @Schema(description = "更新时间")
        private LocalDateTime updatedTime;

}