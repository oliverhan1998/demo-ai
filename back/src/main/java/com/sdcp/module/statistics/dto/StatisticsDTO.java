package com.sdcp.module.statistics.dto;

import lombok.Data;

@Data
public class StatisticsDTO {
    private Long id;
    private String statKey;
    private String statValue;
    private String statUnit;
    private String statLabel;
    private Integer sortOrder;
}
