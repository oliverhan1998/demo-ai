package com.sdcp.module.partner.dto;

import lombok.Data;

@Data
public class PartnerListDTO {
    private Long id;
    private String unitName;
    private String partnerType;
    private String industryType;
    private Integer auditStatus;
    private String contactName;
    private String contactPhone;
    private String logoUrl;
}
