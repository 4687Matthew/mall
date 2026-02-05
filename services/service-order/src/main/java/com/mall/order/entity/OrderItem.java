package com.mall.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mall.api.common.interfaces.Priceable;
import com.mall.money.Money;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import org.springframework.data.annotation.Transient;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* 订单项表实体
*
* @author amd
* @since 2025-10-20
*/
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("order_item")
@Schema(description = "订单项表")
public class OrderItem implements Serializable, Priceable {

        /** 订单项ID，主键自增 */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "订单项ID，主键自增")
        private String id;
        /** 订单ID */
        @Schema(description = "订单ID")
        private String orderId;
        /** SPU ID */
        @Schema(description = "SPU ID")
        private String spuId;
        /** SKU ID */
        @Schema(description = "SKU ID")
        private String skuId;
        /** SKU标题 */
        @Schema(description = "SKU标题")
        private String skuTitle;
        /** SKU图片URL */
        @Schema(description = "SKU图片URL")
        private String skuImage;
        @Schema(description = "商品属性")
        private String attrsText;
        /** 单价（单位：分） */
        @Money
        @Schema(description = "单价（单位：分）")
        private Long price;
        /** 购买数量 */
        @Schema(description = "购买数量")
        private Integer count;
        /** 总金额（单位：分） */
        @Money
        @Schema(description = "总金额（单位：分）")
        private Long totalAmount;
        /** 创建时间 */
        @Schema(description = "创建时间")
        private LocalDateTime createdAt;

        @Money
        @Transient
        @JsonProperty
        private Long totalPrice;

        @Money
        @Transient
        @JsonProperty
        private Long totalPayPrice;

        /**
         * 手动触发计算，建议在组装订单时统一调用
         */
        public void calc() {
                this.totalPrice = (this.price == null || this.count == null)
                        ? 0 : this.price * this.count;
                // 先按总价，后续可减优惠
                this.totalPayPrice = this.totalPrice;
        }

}