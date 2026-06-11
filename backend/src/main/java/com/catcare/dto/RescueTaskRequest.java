package com.catcare.dto;

import com.catcare.entity.RescueTask;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class RescueTaskRequest {

    @NotBlank
    private String title;

    private String description;
    private Long catId;

    @NotNull
    private RescueTask.TaskType taskType;

    private LocalDateTime deadline;
}
