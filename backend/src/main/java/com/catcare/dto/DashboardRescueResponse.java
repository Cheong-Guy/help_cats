package com.catcare.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DashboardRescueResponse {

    private long taskPending;
    private long taskInProgress;
    private long taskCompleted;
    private long rescueRecordCount;
    private long medicalRecordCount;
    private BigDecimal totalExpense;
}

