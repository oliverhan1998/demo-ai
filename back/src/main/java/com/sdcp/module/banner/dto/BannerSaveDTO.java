package com.sdcp.module.banner.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class BannerSaveDTO {
    private String title;
    @NotNull(message = "图片不能为空")
    private Long imageFileId;
    private String linkUrl;
    private Integer sortOrder;
}
