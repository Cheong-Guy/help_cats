package com.catcare.dto;

import com.catcare.entity.RescueExpense;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RescueExpenseResponse {

    private Long id;
    private Long taskId;
    private Long catId;
    private String expenseType;
    private BigDecimal amount;
    private LocalDateTime payTime;
    private String note;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static RescueExpenseResponse from(RescueExpense expense) {
        RescueExpenseResponse resp = new RescueExpenseResponse();
        resp.setId(expense.getId());
        resp.setTaskId(expense.getTaskId());
        resp.setCatId(expense.getCatId());
        resp.setExpenseType(expense.getExpenseType());
        resp.setAmount(expense.getAmount());
        resp.setPayTime(expense.getPayTime());
        resp.setNote(expense.getNote());
        resp.setCreatedBy(expense.getCreatedBy());
        resp.setCreatedAt(expense.getCreatedAt());
        resp.setUpdatedAt(expense.getUpdatedAt());
        return resp;
    }
}

