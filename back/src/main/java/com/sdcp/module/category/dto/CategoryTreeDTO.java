package com.sdcp.module.category.dto;

import lombok.Data;
import java.util.List;

@Data
public class CategoryTreeDTO {
    private Long id;
    private Long parentId;
    private String categoryType;
    private String categoryName;
    private Integer sortOrder;
    private List<CategoryTreeDTO> children;
}
