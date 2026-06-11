package com.catcare.dto;

import com.catcare.entity.RescueTask;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RescueTaskResponse {

    private Long id;
    private String title;
    private String description;
    private Long catId;
    private Long assignedToId;
    private RescueTask.TaskStatus status;
    private RescueTask.TaskType taskType;
    private LocalDateTime deadline;
    private LocalDateTime completedAt;
    private String proofUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static RescueTaskResponse from(RescueTask task) {
        RescueTaskResponse resp = new RescueTaskResponse();
        resp.setId(task.getId());
        resp.setTitle(task.getTitle());
        resp.setDescription(task.getDescription());
        resp.setCatId(task.getCatId());
        resp.setAssignedToId(task.getAssignedToId());
        resp.setStatus(task.getStatus());
        resp.setTaskType(task.getTaskType());
        resp.setDeadline(task.getDeadline());
        resp.setCompletedAt(task.getCompletedAt());
        resp.setProofUrl(task.getProofUrl());
        resp.setCreatedAt(task.getCreatedAt());
        resp.setUpdatedAt(task.getUpdatedAt());
        return resp;
    }
}
