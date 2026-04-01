package com.sdcp.module.category.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class CategorySaveDTO {
    private Long parentId;
    @NotBlank(message = "分类类型不能为空")
    private String categoryType;
    @NotBlank(message = "分类名称不能为空")
    private String categoryName;
    private Integer sortOrder;
}
