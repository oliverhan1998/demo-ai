package com.sdcp.module.banner.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.sdcp.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_banner")
public class Banner extends BaseEntity {
    private String title;
    private Long imageFileId;
    private String linkUrl;
    private Integer sortOrder;
}
