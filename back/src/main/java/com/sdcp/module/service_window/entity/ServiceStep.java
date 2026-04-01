package com.sdcp.module.service_window.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;

@Data
@TableName("t_service_step")
public class ServiceStep implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long serviceItemId;
    private Integer stepNo;
    private String title;
    private String description;
    private Integer sortOrder;
}
