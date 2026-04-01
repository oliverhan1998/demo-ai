package com.sdcp.module.partner.dto;

import com.sdcp.module.file.dto.AttachmentDTO;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PartnerDetailDTO {
    private Long id;
    private String unitName;
    private String uniformCode;
    private String partnerType;
    private String unitNature;
    private String industryType;
    private String contactName;
    private String contactPhone;
    private String email;
    private String officialWebsiteLink;
    private String synopsis;
    private Integer starRating;
    private Integer auditStatus;
    private String auditRemark;
    private String logoUrl;
    private List<AttachmentDTO> businessLicense;
    private List<AttachmentDTO> commitmentLetter;
    private LocalDateTime createTime;
}
