package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catcare.entity.Cat;
import com.catcare.entity.RescueTask;
import com.catcare.entity.User;
import com.catcare.mapper.CatMapper;
import com.catcare.mapper.RescueTaskMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class RescueTaskService {

    @Autowired
    private RescueTaskMapper rescueTaskMapper;

    @Autowired
    private CatMapper catMapper;

    public RescueTask createTask(RescueTask task, Long catId) {
        if (catId != null) {
            Cat cat = catMapper.selectById(catId);
            if (cat == null) {
                throw new RuntimeException("Cat not found");
            }
            task.setCatId(catId);
        }
        rescueTaskMapper.insert(task);
        return task;
    }

    public IPage<RescueTask> getTasks(int page, int size) {
        Page<RescueTask> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<RescueTask> wrapper = new LambdaQueryWrapper<RescueTask>()
            .orderByDesc(RescueTask::getCreatedAt);
        return rescueTaskMapper.selectPage(mpPage, wrapper);
    }

    public RescueTask claimTask(Long taskId, User user) {
        RescueTask task = getTaskById(taskId);
        if (task.getStatus() != RescueTask.TaskStatus.PENDING) {
            throw new RuntimeException("Task is not claimable");
        }
        task.setAssignedToId(user.getId());
        task.setStatus(RescueTask.TaskStatus.IN_PROGRESS);
        rescueTaskMapper.updateById(task);
        return task;
    }

    public RescueTask reviewClaim(Long taskId, boolean approved) {
        RescueTask task = getTaskById(taskId);
        if (task.getStatus() != RescueTask.TaskStatus.IN_PROGRESS) {
            throw new RuntimeException("Task is not in reviewable status");
        }
        if (!approved) {
            task.setAssignedToId(null);
            task.setStatus(RescueTask.TaskStatus.PENDING);
            rescueTaskMapper.updateById(task);
        }
        return task;
    }

    public RescueTask completeTask(Long taskId, User user, String proofUrl) {
        RescueTask task = getTaskById(taskId);
        if (task.getStatus() != RescueTask.TaskStatus.IN_PROGRESS) {
            throw new RuntimeException("Task is not in progress");
        }
        if (task.getAssignedToId() == null || !task.getAssignedToId().equals(user.getId())) {
            throw new RuntimeException("Only assignee can complete this task");
        }
        task.setProofUrl(proofUrl);
        task.setCompletedAt(LocalDateTime.now());
        task.setStatus(RescueTask.TaskStatus.COMPLETED);
        rescueTaskMapper.updateById(task);
        return task;
    }

    private RescueTask getTaskById(Long taskId) {
        RescueTask task = rescueTaskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("Task not found");
        }
        return task;
    }
}
