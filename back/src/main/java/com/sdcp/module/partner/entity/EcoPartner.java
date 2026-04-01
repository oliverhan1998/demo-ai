package com.sdcp.module.partner.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.sdcp.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_eco_partner")
public class EcoPartner extends BaseEntity {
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
    private String unitId;
    private Integer starRating;
    private Integer isPromote;
    private Integer weightLevel;
    private Integer auditStatus;
    private String auditRemark;
    private Integer isDisplay;
    private Long fileId1;
    private Long fileId2;
    private Long fileId3;
    private Long fileId4;
    private Long fileId5;
    private Long coverFile;
    private Long userId;
}
