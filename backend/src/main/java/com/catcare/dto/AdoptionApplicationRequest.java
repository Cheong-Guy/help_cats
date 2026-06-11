package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class AdoptionApplicationRequest {

    @NotBlank(message = "Reason is required")
    private String reason;
}

