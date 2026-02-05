package com.mall.entity;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * SKU表（库存量单位）实体
 *
 * @author amd
 * @since 2025-09-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("sku")
@Schema(description = "SKU表（库存量单位）")
public class Sku implements Serializable {

        /** SKU ID，主键自增 */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "SKU ID，主键自增")
        private Long id;
        /** 所属SPU ID */
        @Schema(description = "所属SPU ID")
        private Long spuId;
        /** SKU标题 */
        @Schema(description = "SKU标题")
        private String title;
        /** 价格（单位：分） */
        @Schema(description = "价格（单位：分）")
        private Long price;
        /** 库存数量 */
        @Schema(description = "库存数量")
        private Integer stockNum;
        /** 锁定库存数量（下单未支付） */
        @Schema(description = "锁定库存数量（下单未支付）")
        private Integer lockNum;
        /** 销售数量 */
        @Schema(description = "销售数量")
        private Integer saleNum;
        /** 图片URL数组，格式：[\"url1\",\"url2\"] */
        @Schema(description = "图片URL数组，格式：[\"url1\",\"url2\"]")
        private String images;
        /** 属性索引串，格式：{"颜色":"红","内存":"8G"} */
        @Schema(description = "属性索引串，格式：颜色_红色,内存_8G")
        private String attribute;
        /** 状态：1-正常，2-下架，3-删除 */
        @Schema(description = "状态：1-正常，2-下架，3-删除")
        private Integer status;
        /** 创建时间 */
        @Schema(description = "创建时间")
        private LocalDateTime createdAt;
        /** 更新时间 */
        @Schema(description = "更新时间")
        private LocalDateTime updatedAt;
        @Schema(description = "乐观锁")
        private Integer version;

        /* ---------------- 非数据库字段 ---------------- */
        public List<String> getImageList() {
                return JSON.isValid(images)
                        ? JSON.parseArray(images, String.class)
                        : Collections.emptyList();
        }

// 如需扩展，可在此处手动添加 @TableField(exist = false)
}