package com.catcare.dto;

import lombok.Data;

@Data
public class DashboardAdoptionResponse {

    private long postPublished;
    private long postClosed;
    private long applicationPending;
    private long applicationApproved;
    private long applicationRejected;
    private long reviewCount;
}
