package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class RejectRequest {

    @NotBlank
    private String rejectionReason;
}
