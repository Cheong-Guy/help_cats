package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class TaskCompleteRequest {

    @NotBlank
    private String proofUrl;
}
