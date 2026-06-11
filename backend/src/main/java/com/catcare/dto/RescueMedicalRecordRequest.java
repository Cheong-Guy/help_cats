package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class RescueMedicalRecordRequest {

    private Long taskId;

    @NotNull(message = "Cat id is required")
    private Long catId;

    private String vetHospital;
    private String diagnosis;
    private String treatment;
    private LocalDateTime recordTime;
}

