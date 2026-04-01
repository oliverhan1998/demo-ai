package com.sdcp.module.partner.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class PartnerAuditDTO {
    @NotNull(message = "审核状态不能为空")
    private Integer auditStatus;
    private String auditRemark;
}
