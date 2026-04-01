package com.sdcp.module.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.sdcp.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_product")
public class Product extends BaseEntity {
    private String productName;
    private String shopName;
    private Long categoryId;
    private Long regionId;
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
    private String description;
}
