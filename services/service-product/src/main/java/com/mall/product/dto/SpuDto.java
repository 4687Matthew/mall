package com.mall.product.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mall.api.common.vo.SalePropertyVo;
import com.mall.api.product.vo.SubCategory;
import com.mall.product.entity.Brand;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * SKU表（库存量单位）实体
 *
 * @author amd
 * @since 2025-09-19
 */
@Data
public class SpuDto<T> {

    /** SPU ID，主键自增 */
    @Schema(title = "SPU ID，主键自增")
    private String id;
    /** 商品名称 */
    @Schema(description = "商品名称")
    private String name;
    /** 商品副标题 */
    @Schema(description = "商品副标题")
    private String subTitle;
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
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    private SubCategory category;
    private Brand brand;

    private List<T> data;
    /* 销售属性（规格、颜色、数量...） */
    private List<SalePropertyVo> saleProperties;

}
