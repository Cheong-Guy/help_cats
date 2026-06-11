package com.catcare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.catcare.dto.ApiResponse;
import com.catcare.dto.OperationLogResponse;
import com.catcare.dto.PageResponse;
import com.catcare.entity.OperationLog;
import com.catcare.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/logs")
@Validated
public class AdminOperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping
    public ApiResponse<PageResponse<OperationLogResponse>> list(
        @RequestParam(required = false) String module,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
        IPage<OperationLog> data = operationLogService.list(module, page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, OperationLogResponse::from));
    }
}
