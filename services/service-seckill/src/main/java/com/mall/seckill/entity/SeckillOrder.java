package com.mall.seckill.entity;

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
* 秒杀订单表实体
*
* @author amd
* @since 2025-11-26
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("seckill_order")
@Schema(description = "秒杀订单表")
public class SeckillOrder implements Serializable {

        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "秒杀订单ID（使用订单ID）")
        private String id;

        @Schema(description = "订单编号")
        private String orderNo;

        @Schema(description = "用户ID")
        private String userId;

        @Schema(description = "秒杀商品项ID")
        private String itemId;

        @Schema(description = "商品数量")
        private Integer count;

        @Money
        @Schema(description = "支付金额（单位：分）")
        private Long payAmount;

        @Schema(description = "订单状态：0-未支付，1-已支付")
        private Boolean status;

        @Schema(description = "支付时间")
        private LocalDateTime payTime;

        @Schema(description = "创建时间")
        private LocalDateTime createdTime;

/* ---------------- 非数据库字段 ---------------- */

// 如需扩展，可在此处手动添加 @TableField(exist = false)

}