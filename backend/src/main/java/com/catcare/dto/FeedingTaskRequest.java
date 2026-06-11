package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDate;

@Data
public class FeedingTaskRequest {

    @NotNull(message = "Point id is required")
    private Long pointId;

    @NotBlank(message = "Task title is required")
    @Size(max = 120, message = "Task title is too long")
    private String title;

    private String description;

    @NotNull(message = "Task date is required")
    private LocalDate taskDate;
}

