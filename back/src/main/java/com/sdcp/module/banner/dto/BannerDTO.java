package com.sdcp.module.banner.dto;

import lombok.Data;

@Data
public class BannerDTO {
    private Long id;
    private String title;
    private Long imageFileId;
    private String imageUrl;
    private String linkUrl;
    private Integer sortOrder;
}
