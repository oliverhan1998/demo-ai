package com.sdcp.module.system.dto;

import lombok.Data;

@Data
public class DashboardOverviewDTO {
    private long userCount;
    private long productCount;
    private long pendingInteractCount;
    private long pendingPartnerCount;
}
