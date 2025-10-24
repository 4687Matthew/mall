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
* 订单项表实体
*
* @author amd
* @since 2025-10-20
*/
@Getter
@Setter
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("order_item")
@Schema(description = "订单项表")
public class OrderItem implements Serializable {

        /** 订单项ID，主键自增 */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "订单项ID，主键自增")
        private Long id;
        /** 订单ID */
        @Schema(description = "订单ID")
        private Long orderId;
        /** SPU ID */
        @Schema(description = "SPU ID")
        private Long spuId;
        /** SKU ID */
        @Schema(description = "SKU ID")
        private Long skuId;
        /** SKU标题 */
        @Schema(description = "SKU标题")
        private String skuTitle;
        /** SKU图片URL */
        @Schema(description = "SKU图片URL")
        private String skuImage;
        /** 单价（单位：分） */
        @Schema(description = "单价（单位：分）")
        private Long price;
        /** 购买数量 */
        @Schema(description = "购买数量")
        private Integer num;
        /** 总金额（单位：分） */
        @Schema(description = "总金额（单位：分）")
        private Long totalAmount;
        /** 创建时间 */
        @Schema(description = "创建时间")
        private LocalDateTime createdAt;

/* ---------------- 非数据库字段 ---------------- */

// 如需扩展，可在此处手动添加 @TableField(exist = false)
}