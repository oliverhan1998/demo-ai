package com.sdcp.module.service_window.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.sdcp.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_service_item")
public class ServiceItem extends BaseEntity {
    private String title;
    private Long categoryId;
}
