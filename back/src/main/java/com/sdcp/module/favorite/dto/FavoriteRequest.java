package com.sdcp.module.favorite.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class FavoriteRequest {
    @NotNull(message = "目标ID不能为空")
    private Long targetId;
    private String targetType = "product";
}
