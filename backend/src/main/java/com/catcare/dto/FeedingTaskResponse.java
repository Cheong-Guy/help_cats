package com.catcare.dto;

import com.catcare.entity.FeedingTask;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class FeedingTaskResponse {

    private Long id;
    private Long pointId;
    private String title;
    private String description;
    private LocalDate taskDate;
    private FeedingTask.TaskStatus status;
    private Long claimerId;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FeedingTaskResponse from(FeedingTask task) {
        FeedingTaskResponse resp = new FeedingTaskResponse();
        resp.setId(task.getId());
        resp.setPointId(task.getPointId());
        resp.setTitle(task.getTitle());
        resp.setDescription(task.getDescription());
        resp.setTaskDate(task.getTaskDate());
        resp.setStatus(task.getStatus());
        resp.setClaimerId(task.getClaimerId());
        resp.setCreatedBy(task.getCreatedBy());
        resp.setCreatedAt(task.getCreatedAt());
        resp.setUpdatedAt(task.getUpdatedAt());
        return resp;
    }
}

