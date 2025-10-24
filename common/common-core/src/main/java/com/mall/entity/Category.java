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

/**
 * 商品分类表实体
 *
 * @author amd
 * @since 2025-09-25
 */
@Getter
@Setter
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("category")
@Schema(description = "商品分类表")
public class Category implements Serializable {

        /** 分类ID，主键自增 */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "分类ID，主键自增")
        private Long id;
        /** 分类名称 */
        @Schema(description = "分类名称")
        private String name;
        /** 父分类ID，0表示顶级分类 */
        @Schema(description = "父分类ID，0表示顶级分类")
        private Long parentId;
        /** 分类层级：1-一级分类，2-二级分类 */
        @Schema(description = "分类层级：1-一级分类，2-二级分类")
        private Boolean level;
        /** 分类路径 */
        @Schema(description = "分类路径")
        private String path;
        /** 排序序号 */
        @Schema(description = "排序序号")
        private Integer sort;

        /* ---------------- 非数据库字段 ---------------- */

// 如需扩展，可在此处手动添加 @TableField(exist = false)
}