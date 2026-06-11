package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class FeedingRecordRequest {

    @NotNull(message = "Task id is required")
    private Long taskId;

    private Long catId;
    private String foodType;
    private BigDecimal quantity;
    private String note;
    private String photos;
}

