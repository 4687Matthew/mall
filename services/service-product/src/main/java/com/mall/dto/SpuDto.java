package com.mall.dto;

import com.mall.api.common.vo.SalePropertyVo;
import com.mall.entity.Brand;
import com.mall.api.search.model.SkuEs;
import com.mall.vo.SubCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * SKU表（库存量单位）实体
 *
 * @author amd
 * @since 2025-09-19
 */
@Data
public class SpuDto {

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
    @Schema(description = "创建时间")
    private Date createdAt;
    /** 更新时间 */
    @Schema(description = "更新时间")
    private Date updatedAt;

    private SubCategory category;
    private Brand brand;

    private List<SkuEs> data;
    /* 销售属性（规格、颜色、数量...） */
    private List<SalePropertyVo> saleProperties;

}
