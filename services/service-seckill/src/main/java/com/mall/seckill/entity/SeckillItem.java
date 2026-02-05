package com.mall.seckill.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mall.money.Money;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* 秒杀商品项表实体
*
* @author amd
* @since 2025-11-26
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("seckill_item")
@Schema(description = "秒杀商品项表")
public class SeckillItem implements Serializable {


        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "秒杀商品项ID，主键自增")
        private String id;

        @Schema(description = "秒杀活动ID")
        private String activityId;

        @Schema(description = "SPU ID")
        private String spuId;

        @Money
        @Schema(description = "秒杀价格（单位：分）")
        private Long killPrice;

        @Schema(description = "秒杀库存数量")
        private Integer stockCount;

        @Schema(description = "已售数量")
        private Integer saleNum;

        @Schema(description = "限购数量")
        private Integer limitBuy;

        @Schema(description = "是否为热门商品,(1是0否)")
        private Integer islock;

        @Schema(description = "创建时间")
        private LocalDateTime createdTime;

        @Getter
        public static class Status{
                // 库存不足
                public static final int STORE_NOT_FULL = 0;
                // 库存足够下单
                public static final int STORE_FULL_ORDER_SUCCESS = 1;
        }

}