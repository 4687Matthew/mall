package com.mall.entity;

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
import java.util.Date;

/**
 * 广告项表实体
 *
 * @author amd
 * @since 2025-09-20
 */
@Getter
@Setter
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("ad_item")
@Schema(description = "广告项表")
public class AdItem implements Serializable {

        /** 广告项ID，主键自增 */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "广告项ID，主键自增")
        private Long id;
        /** 广告位ID */
        @Schema(description = "广告位ID")
        private Long slotId;
        /** 商品SKU ID */
        @Schema(description = "商品SKU ID")
        private Long skuId;
        /** 广告标题 */
        @Schema(description = "广告标题")
        private String title;
        /** 广告图片URL */
        @Schema(description = "广告图片URL")
        private String image;
        /** 排序序号（越小越靠前） */
        @Schema(description = "排序序号（越小越靠前）")
        private Integer sort;
        /** 广告开始时间 */
        @Schema(description = "广告开始时间")
        private Date startTime;
        /** 广告结束时间 */
        @Schema(description = "广告结束时间")
        private Date endTime;
        /** 是否上线：1-是，0-否 */
        @Schema(description = "是否上线：1-是，0-否")
        private Boolean online;
        /** 创建时间 */
        @Schema(description = "创建时间")
        private LocalDateTime createdAt;

        /* ---------------- 非数据库字段 ---------------- */

// 如需扩展，可在此处手动添加 @TableField(exist = false)
}