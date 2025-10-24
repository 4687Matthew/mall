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
import java.util.Date;

/**
* SPU表（标准产品单位）实体
*
* @author amd
* @since 2025-10-12
*/
@Getter
@Setter
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("spu")
@Schema(description = "SPU表（标准产品单位）")
public class Spu implements Serializable {

        /** SPU ID，主键自增 */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "SPU ID，主键自增")
        private String id;
        /** 商品名称 */
        @Schema(description = "商品名称")
        private String name;
        /** 商品副标题 */
        @Schema(description = "商品副标题")
        private String subTitle;
        /** 品牌ID */
        @Schema(description = "品牌ID")
        private String brandId;
        /** 分类ID（叶子类目） */
        @Schema(description = "分类ID（叶子类目）")
        private String categoryId;
        /** 状态：0-删除，1-下架，2-上架 */
        @Schema(description = "状态：0-删除，1-下架，2-上架")
        private Byte status;
        /** 审核状态：0-未审，1-通过，2-拒绝 */
        @Schema(description = "审核状态：0-未审，1-通过，2-拒绝")
        private Boolean auditStatus;
        /** PC端详情HTML */
        @Schema(description = "PC端详情HTML")
        private String detailHtml;
        /** 售后服务说明 */
        @Schema(description = "售后服务说明")
        private String afterService;
        /** 创建时间 */
        @Schema(description = "创建时间")
        private Date createdAt;
        /** 更新时间 */
        @Schema(description = "更新时间")
        private Date updatedAt;

/* ---------------- 非数据库字段 ---------------- */

// 如需扩展，可在此处手动添加 @TableField(exist = false)
}