package com.mall.seckill.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* 秒杀活动表实体
*
* @author amd
* @since 2025-11-26
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("seckill_activity")
@Schema(description = "秒杀活动表")
public class SeckillActivity implements Serializable {


        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "秒杀活动ID，主键自增")
        private String id;

        @Schema(description = "活动标题")
        private String title;

        @Schema(description = "活动开始时间")
        private LocalDateTime startTime;

        @Schema(description = "活动结束时间")
        private LocalDateTime endTime;

        @Schema(description = "活动分类：0-每日特价，1-商品秒杀，2-大牌闪购，3-品类秒杀，4-节日活动")
        private Integer type;

        @Schema(description = "创建时间")
        private LocalDateTime createdTime;


}