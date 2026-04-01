package com.sdcp.module.banner.dto;

import lombok.Data;

@Data
public class PartnerLogoDTO {
    private Long id;
    private String partnerName;
    private Long logoFileId;
    private String logoUrl;
    private String website;
    private Integer sortOrder;
}
