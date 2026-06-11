package com.catcare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.catcare.dto.ApiResponse;
import com.catcare.dto.FeedingPointRequest;
import com.catcare.dto.FeedingPointResponse;
import com.catcare.dto.FeedingRecordRequest;
import com.catcare.dto.FeedingRecordResponse;
import com.catcare.dto.FeedingTaskRequest;
import com.catcare.dto.FeedingTaskResponse;
import com.catcare.dto.InventoryFlowRequest;
import com.catcare.dto.InventoryFlowResponse;
import com.catcare.dto.InventoryItemRequest;
import com.catcare.dto.InventoryItemResponse;
import com.catcare.dto.PageResponse;
import com.catcare.entity.FeedingPoint;
import com.catcare.entity.FeedingRecord;
import com.catcare.entity.FeedingTask;
import com.catcare.entity.InventoryFlow;
import com.catcare.entity.InventoryItem;
import com.catcare.entity.User;
import com.catcare.service.FeedingService;
import com.catcare.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/feeding")
@Validated
public class FeedingController {

    @Autowired
    private FeedingService feedingService;

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping("/points")
    public ApiResponse<List<FeedingPointResponse>> points() {
        List<FeedingPointResponse> data = feedingService.listPoints().stream()
            .map(FeedingPointResponse::from)
            .collect(Collectors.toList());
        return ApiResponse.success(data);
    }

    @PostMapping("/points")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<FeedingPointResponse> createPoint(@AuthenticationPrincipal User user,
                                                         @Valid @RequestBody FeedingPointRequest request,
                                                         HttpServletRequest httpRequest) {
        FeedingPoint point = new FeedingPoint();
        point.setName(request.getName());
        point.setLocation(request.getLocation());
        point.setLatitude(request.getLatitude());
        point.setLongitude(request.getLongitude());
        point.setDescription(request.getDescription());
        FeedingPoint saved = feedingService.createPoint(point, user);
        operationLogService.log(
            user.getId(),
            "FEEDING",
            "CREATE_POINT",
            "pointId=" + saved.getId(),
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(FeedingPointResponse.from(saved));
    }

    @PutMapping("/points/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<FeedingPointResponse> updatePoint(@PathVariable Long id,
                                                         @Valid @RequestBody FeedingPointRequest request,
                                                         @AuthenticationPrincipal User user,
                                                         HttpServletRequest httpRequest) {
        FeedingPoint point = new FeedingPoint();
        point.setName(request.getName());
        point.setLocation(request.getLocation());
        point.setLatitude(request.getLatitude());
        point.setLongitude(request.getLongitude());
        point.setDescription(request.getDescription());
        FeedingPoint saved = feedingService.updatePoint(id, point);
        operationLogService.log(
            user.getId(),
            "FEEDING",
            "UPDATE_POINT",
            "pointId=" + id,
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(FeedingPointResponse.from(saved));
    }

    @GetMapping("/tasks")
    public ApiResponse<PageResponse<FeedingTaskResponse>> listTasks(
        @RequestParam(required = false) FeedingTask.TaskStatus status,
        @RequestParam(required = false) LocalDate taskDate,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
        IPage<FeedingTask> data = feedingService.listTasks(status, taskDate, page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, FeedingTaskResponse::from));
    }

    @PostMapping("/tasks")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<FeedingTaskResponse> createTask(@AuthenticationPrincipal User user,
                                                       @Valid @RequestBody FeedingTaskRequest request,
                                                       HttpServletRequest httpRequest) {
        FeedingTask task = new FeedingTask();
        task.setPointId(request.getPointId());
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setTaskDate(request.getTaskDate());
        FeedingTask saved = feedingService.createTask(task, user);
        operationLogService.log(
            user.getId(),
            "FEEDING",
            "CREATE_TASK",
            "taskId=" + saved.getId(),
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(FeedingTaskResponse.from(saved));
    }

    @PostMapping("/tasks/{id}/claim")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<FeedingTaskResponse> claimTask(@PathVariable Long id,
                                                      @AuthenticationPrincipal User user,
                                                      HttpServletRequest httpRequest) {
        FeedingTask task = feedingService.claimTask(id, user);
        operationLogService.log(
            user.getId(),
            "FEEDING",
            "CLAIM_TASK",
            "taskId=" + id,
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(FeedingTaskResponse.from(task));
    }

    @PostMapping("/tasks/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<FeedingTaskResponse> completeTask(@PathVariable Long id,
                                                         @AuthenticationPrincipal User user,
                                                         HttpServletRequest httpRequest) {
        FeedingTask task = feedingService.completeTask(id, user);
        operationLogService.log(
            user.getId(),
            "FEEDING",
            "COMPLETE_TASK",
            "taskId=" + id,
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(FeedingTaskResponse.from(task));
    }

    @GetMapping("/records")
    public ApiResponse<PageResponse<FeedingRecordResponse>> listRecords(
        @RequestParam(required = false) Long taskId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
        IPage<FeedingRecord> data = feedingService.listRecords(taskId, page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, FeedingRecordResponse::from));
    }

    @PostMapping("/records")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<FeedingRecordResponse> createRecord(@AuthenticationPrincipal User user,
                                                           @Valid @RequestBody FeedingRecordRequest request,
                                                           HttpServletRequest httpRequest) {
        FeedingRecord record = new FeedingRecord();
        record.setTaskId(request.getTaskId());
        record.setCatId(request.getCatId());
        record.setFoodType(request.getFoodType());
        record.setQuantity(request.getQuantity());
        record.setNote(request.getNote());
        record.setPhotos(request.getPhotos());
        FeedingRecord saved = feedingService.createRecord(record, user);
        operationLogService.log(
            user.getId(),
            "FEEDING",
            "CREATE_RECORD",
            "recordId=" + saved.getId() + ", taskId=" + saved.getTaskId(),
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(FeedingRecordResponse.from(saved));
    }

    @GetMapping("/inventory/items")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<List<InventoryItemResponse>> listItems() {
        List<InventoryItemResponse> data = feedingService.listItems().stream()
            .map(InventoryItemResponse::from)
            .collect(Collectors.toList());
        return ApiResponse.success(data);
    }

    @PostMapping("/inventory/items")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<InventoryItemResponse> createItem(@AuthenticationPrincipal User user,
                                                         @Valid @RequestBody InventoryItemRequest request,
                                                         HttpServletRequest httpRequest) {
        InventoryItem item = new InventoryItem();
        item.setName(request.getName());
        item.setCategory(request.getCategory());
        item.setUnit(request.getUnit());
        item.setQuantity(request.getQuantity());
        item.setWarningLine(request.getWarningLine());
        InventoryItem saved = feedingService.createItem(item);
        operationLogService.log(
            user.getId(),
            "FEEDING",
            "CREATE_INVENTORY_ITEM",
            "itemId=" + saved.getId(),
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(InventoryItemResponse.from(saved));
    }

    @PostMapping("/inventory/items/{id}/flows")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<InventoryFlowResponse> createFlow(@PathVariable Long id,
                                                         @AuthenticationPrincipal User user,
                                                         @Valid @RequestBody InventoryFlowRequest request,
                                                         HttpServletRequest httpRequest) {
        InventoryFlow flow = feedingService.createFlow(
            id,
            request.getFlowType(),
            request.getChangeAmount(),
            request.getReason(),
            user
        );
        operationLogService.log(
            user.getId(),
            "FEEDING",
            "CREATE_INVENTORY_FLOW",
            "flowId=" + flow.getId() + ", itemId=" + id + ", type=" + request.getFlowType(),
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(InventoryFlowResponse.from(flow));
    }

    @GetMapping("/inventory/flows")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<PageResponse<InventoryFlowResponse>> listFlows(
        @RequestParam(required = false) Long itemId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
        IPage<InventoryFlow> data = feedingService.listFlows(itemId, page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, InventoryFlowResponse::from));
    }
}
