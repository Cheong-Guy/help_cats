package com.catcare.controller;

import com.catcare.dto.ApiResponse;
import com.catcare.dto.DashboardAdoptionResponse;
import com.catcare.dto.DashboardCatsResponse;
import com.catcare.dto.DashboardFeedingResponse;
import com.catcare.dto.DashboardRescueResponse;
import com.catcare.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/cats")
    public ApiResponse<DashboardCatsResponse> cats() {
        return ApiResponse.success(dashboardService.cats());
    }

    @GetMapping("/feeding")
    public ApiResponse<DashboardFeedingResponse> feeding() {
        return ApiResponse.success(dashboardService.feeding());
    }

    @GetMapping("/rescue")
    public ApiResponse<DashboardRescueResponse> rescue() {
        return ApiResponse.success(dashboardService.rescue());
    }

    @GetMapping("/adoption")
    public ApiResponse<DashboardAdoptionResponse> adoption() {
        return ApiResponse.success(dashboardService.adoption());
    }
}
