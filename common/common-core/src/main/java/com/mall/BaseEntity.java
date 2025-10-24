package com.mall;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Data
@Schema(description = "基础实体类")
public class BaseEntity {
    /** 主键标识 */
    @Schema(description = "主键")
    private String id ;
    /** 创建日期 */
    @Schema(description = "创建日期")
    private Date createTime ;
    /** 创建人 */
    @Schema(hidden = true)
    private String createBy ;
    /** 备注 */
    @Schema(description = "备注")
    private String remark ;

}
