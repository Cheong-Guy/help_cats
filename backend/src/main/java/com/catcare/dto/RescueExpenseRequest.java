package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RescueExpenseRequest {

    private Long taskId;
    private Long catId;
    private String expenseType;

    @NotNull(message = "Expense amount is required")
    private BigDecimal amount;

    private LocalDateTime payTime;
    private String note;
}

