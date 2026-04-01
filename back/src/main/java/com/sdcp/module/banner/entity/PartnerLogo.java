package com.sdcp.module.banner.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.sdcp.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_partner_logo")
public class PartnerLogo extends BaseEntity {
    private String partnerName;
    private Long logoFileId;
    private String website;
    private Integer sortOrder;
}
