package com.sdcp.module.statistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("t_computing_statistics")
public class ComputingStatistics implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Long id;
    private String statKey;
    private String statValue;
    private String statUnit;
    private String statLabel;
    private Integer sortOrder;
    private LocalDateTime updateTime;
}
