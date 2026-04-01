package com.sdcp.module.product.dto;

import com.sdcp.common.base.BasePageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductQueryDTO extends BasePageQuery {
    private String keyword;
    private Long categoryId;
    private Long regionId;
    private String sortBy = "comprehensive";
    private String sortDir = "DESC";
    /** 管理端状态筛选：0=上架, 1=下架；null=全部 */
    private Integer status;
}
