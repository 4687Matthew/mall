package com.mall.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
@Schema(description = "分页参数")
public class PageParams<T> {
    //当前页码
    @Schema(description = "当前页码")
    private Integer pageNo;

    //每页显示条数
    @Schema(description = "每页显示条数")
    private Integer pageSize;

    //查询参数
    @Schema(description = "查询参数")
    private T params;

    @Schema(hidden = true)
    public Page<T> getPage() {
        return new Page<T>(pageNo, pageSize);
    }
}
