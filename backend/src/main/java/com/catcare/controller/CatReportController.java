package com.catcare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.catcare.dto.ApiResponse;
import com.catcare.dto.CatReportResponse;
import com.catcare.dto.PageResponse;
import com.catcare.entity.CatReport;
import com.catcare.entity.User;
import com.catcare.service.CatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cat-reports")
public class CatReportController {

    @Autowired
    private CatService catService;

    @GetMapping("/me")
    public ApiResponse<PageResponse<CatReportResponse>> myReports(@AuthenticationPrincipal User user,
                                                                  @RequestParam(defaultValue = "0") int page,
                                                                  @RequestParam(defaultValue = "10") int size) {
        IPage<CatReport> data = catService.getReportsByReporter(user.getId(), page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, CatReportResponse::from));
    }
}
