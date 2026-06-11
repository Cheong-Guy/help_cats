package com.catcare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.catcare.dto.ApiResponse;
import com.catcare.dto.PageResponse;
import com.catcare.dto.RescueTaskRequest;
import com.catcare.dto.RescueTaskResponse;
import com.catcare.dto.TaskCompleteRequest;
import com.catcare.dto.TaskReviewRequest;
import com.catcare.entity.RescueTask;
import com.catcare.entity.User;
import com.catcare.service.RescueTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@Validated
public class RescueTaskController {

    @Autowired
    private RescueTaskService rescueTaskService;

    @PostMapping("/admin/tasks")
    public ApiResponse<RescueTaskResponse> create(@Valid @RequestBody RescueTaskRequest request) {
        RescueTask task = new RescueTask();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setTaskType(request.getTaskType());
        task.setDeadline(request.getDeadline());
        RescueTask saved = rescueTaskService.createTask(task, request.getCatId());
        return ApiResponse.success(RescueTaskResponse.from(saved));
    }

    @GetMapping("/tasks")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<PageResponse<RescueTaskResponse>> list(@RequestParam(defaultValue = "0") int page,
                                                              @RequestParam(defaultValue = "10") int size) {
        IPage<RescueTask> data = rescueTaskService.getTasks(page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, RescueTaskResponse::from));
    }

    @PostMapping("/tasks/{id}/claim")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<RescueTaskResponse> claim(@PathVariable Long id,
                                                 @AuthenticationPrincipal User user) {
        RescueTask task = rescueTaskService.claimTask(id, user);
        return ApiResponse.success(RescueTaskResponse.from(task));
    }

    @PostMapping("/admin/tasks/{id}/review")
    public ApiResponse<RescueTaskResponse> review(@PathVariable Long id,
                                                  @Valid @RequestBody TaskReviewRequest request) {
        RescueTask task = rescueTaskService.reviewClaim(id, Boolean.TRUE.equals(request.getApproved()));
        return ApiResponse.success(RescueTaskResponse.from(task));
    }

    @PostMapping("/tasks/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<RescueTaskResponse> complete(@PathVariable Long id,
                                                    @AuthenticationPrincipal User user,
                                                    @Valid @RequestBody TaskCompleteRequest request) {
        RescueTask task = rescueTaskService.completeTask(id, user, request.getProofUrl());
        return ApiResponse.success(RescueTaskResponse.from(task));
    }
}
