package com.sdcp.module.product.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductListDTO {
    private Long id;
    private String productName;
    private String shopName;
    private Long categoryId;
    private String categoryName;
    private Long regionId;
    private String regionName;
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
    private Integer salesCount;
    private Boolean isFavorited;
    private Integer dataStatus;
}
