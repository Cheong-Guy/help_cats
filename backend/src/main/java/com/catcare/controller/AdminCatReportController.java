package com.catcare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.catcare.dto.ApiResponse;
import com.catcare.dto.CatReportResponse;
import com.catcare.dto.PageResponse;
import com.catcare.dto.RejectRequest;
import com.catcare.entity.CatReport;
import com.catcare.service.CatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/admin/cat-reports")
@Validated
public class AdminCatReportController {

    @Autowired
    private CatService catService;

    @GetMapping
    public ApiResponse<PageResponse<CatReportResponse>> list(@RequestParam(defaultValue = "0") int page,
                                                             @RequestParam(defaultValue = "10") int size,
                                                             @RequestParam(required = false) CatReport.ReportStatus status) {
        IPage<CatReport> data = catService.getReports(status, page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, CatReportResponse::from));
    }

    @PostMapping("/{id}/approve")
    public ApiResponse<CatReportResponse> approve(@PathVariable Long id) {
        CatReport approved = catService.approveCatReport(id);
        return ApiResponse.success(CatReportResponse.from(approved));
    }

    @PostMapping("/{id}/reject")
    public ApiResponse<CatReportResponse> reject(@PathVariable Long id, @Valid @RequestBody RejectRequest request) {
        CatReport rejected = catService.rejectCatReport(id, request.getRejectionReason());
        return ApiResponse.success(CatReportResponse.from(rejected));
    }
}
