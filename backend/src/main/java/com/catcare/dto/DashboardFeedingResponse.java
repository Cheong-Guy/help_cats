package com.catcare.dto;

import lombok.Data;

@Data
public class DashboardFeedingResponse {

    private long pointCount;
    private long taskPending;
    private long taskClaimed;
    private long taskCompleted;
    private long recordCount;
    private long lowStockCount;
}

