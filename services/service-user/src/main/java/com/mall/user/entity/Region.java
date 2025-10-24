package com.mall.user.entity;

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
* 实体
*
* @author amd
* @since 2025-10-23
*/
@Getter
@Setter
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("region")
@Schema(description = "省市县街道表")
public class Region implements Serializable {

        /** GB/T 2260 6 位码 / 9 位街道码 */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "GB/T 2260 6 位码 / 9 位街道码")
        private String code;
        private String name;
        /** 1 省 2 市 3 区县 4 街道 */
        @Schema(description = "1 省 2 市 3 区县 4 街道")
        private Byte level;
        private String parentCode;
        /** 陕西省/西安市/碑林区/南院门街道 */
        @Schema(description = "陕西省/西安市/碑林区/南院门街道")
        private String path;

}