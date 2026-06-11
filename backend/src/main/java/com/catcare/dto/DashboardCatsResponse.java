package com.catcare.dto;

import lombok.Data;

@Data
public class DashboardCatsResponse {

    private long totalCats;
    private long normalCats;
    private long rescuedCats;
    private long adoptedCats;
    private long pendingReports;
}

