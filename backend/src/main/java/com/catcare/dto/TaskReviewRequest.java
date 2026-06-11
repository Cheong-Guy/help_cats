package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class TaskReviewRequest {

    @NotNull
    private Boolean approved;

    private String reason;
}
