package ${package.Entity};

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
* ${table.comment!}实体
*
* @author ${author}
* @since ${date}
*/
@Getter
@Setter
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("${table.name}")
@Schema(description = "${table.comment!}")
public class ${entity} implements Serializable {

<#list table.fields as field>
    <#if field.keyFlag>
        /** ${field.comment!} */
        @TableId(type = IdType.ASSIGN_ID)
        @Schema(title = "${field.comment!}")
        private ${field.propertyType} ${field.propertyName};
    <#else>
        <#if field.comment?? && field.comment?has_content>
            /** ${field.comment} */
            @Schema(description = "${field.comment}")
        </#if>
        private ${field.propertyType} ${field.propertyName};
    </#if>
</#list>

/* ---------------- 非数据库字段 ---------------- */

// 如需扩展，可在此处手动添加 @TableField(exist = false)
}