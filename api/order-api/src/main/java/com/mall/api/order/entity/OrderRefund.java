package com.mall.api.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mall.money.Money;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* 实体
*
* @author amd
* @since 2025-11-20
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("order_refund")
@Schema()
public class OrderRefund implements Serializable {


        @TableId(type = IdType.ASSIGN_ID)
        @Schema()
        private String id;

        @Schema(description = "退款订单")
        private String orderId;

        @Schema(description = "退款类型: 0整个订单退款，1:指定订单明细退款")
        private Integer refundType;

        @Schema(description = "退款订单明细，当refund_type=1的时候填写该ID")
        private String orderSkuId;

        @Schema(description = "状态，0：申请退款中，1:退款成功，2:退款失败")
        private Integer status;
        private LocalDateTime createTime;
        private LocalDateTime updateTime;
        private String userId;

        @Money
        @Schema(description = "退款金额")
        private Long money;

        @Schema(description = "备注")
        private String remark;

}