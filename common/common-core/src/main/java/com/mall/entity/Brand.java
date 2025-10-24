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
* 品牌表实体
*
* @author amd
* @since 2025-09-19
*/
@Getter
@Setter
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("brand")
@Schema(description = "品牌表")
public class Brand implements Serializable {

        /** 品牌ID，主键自增 */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "品牌ID，主键自增")
        private String id;
        /** 品牌名称 */
        @Schema(description = "品牌名称")
        private String name;
        /** 品牌Logo URL */
        @Schema(description = "品牌Logo URL")
        private String logo;
        /** 品牌名称首字母 */
        @Schema(description = "品牌名称首字母")
        private String initial;
        /** 排序序号 */
        @Schema(description = "排序序号")
        private Integer sort;

/* ---------------- 非数据库字段 ---------------- */

// 如需扩展，可在此处手动添加 @TableField(exist = false)
}