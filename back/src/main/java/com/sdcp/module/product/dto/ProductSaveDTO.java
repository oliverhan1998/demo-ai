package com.sdcp.module.product.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductSaveDTO {
    @NotBlank(message = "产品名称不能为空")
    private String productName;
    private String shopName;
    private Long categoryId;
    private Long regionId;
    @NotNull(message = "价格不能为空")
    private BigDecimal price;
    private String priceUnit;
    private String billingType;
    private String gpuModel;
    private Integer gpuCount;
    private String cpuSpec;
    private String memorySize;
    private String storageSize;
    private String bandwidth;
    private Integer inventory;
    private String description;
    private List<ProductSpecDTO> specList;
}
