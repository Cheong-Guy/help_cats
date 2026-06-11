package com.catcare.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("rescue_tasks")
public class RescueTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;
    private String description;
    private Long catId;

    @TableField("assigned_to")
    private Long assignedToId;

    private TaskStatus status = TaskStatus.PENDING;

    @TableField("task_type")
    private TaskType taskType;

    private LocalDateTime deadline;
    private LocalDateTime completedAt;
    private String proofUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    public enum TaskStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED
    }

    public enum TaskType {
        VET_VISIT,
        NEUTERING,
        FOOD_DELIVERY,
        OTHER
    }
}
