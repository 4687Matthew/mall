package com.mall.api.common.vo;

import lombok.Data;

/**
 * 销售属性可选项（前端筛选用）
 */
@Data
public class PropertyItemVo {
    /** 选项ID（随机UUID） */
    private String id;
    /** 选项名称（如：T350*450*235mm37L两只装、白色） */
    private String name;
    /** 图片 */
    private String picture;
}
