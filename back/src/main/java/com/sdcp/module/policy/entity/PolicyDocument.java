package com.sdcp.module.policy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.sdcp.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_policy_document")
public class PolicyDocument extends BaseEntity {
    private String title;
    private String docNo;
    private String issuedBy;
    private Long categoryId;
    private String content;
    private LocalDate publishDate;
}
