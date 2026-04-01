package com.sdcp.module.partner.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class PartnerApplyDTO {
    @NotBlank(message = "企业名称不能为空")
    private String unitName;
    private String uniformCode;
    private String partnerType;
    private String unitNature;
    private String industryType;
    @NotBlank(message = "联系人不能为空")
    private String contactName;
    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;
    private String email;
    private String officialWebsiteLink;
    private String synopsis;
    private Long fileId1;
    private Long fileId2;
    private Long fileId5;
}
