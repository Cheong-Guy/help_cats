package com.catcare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.catcare.dto.ApiResponse;
import com.catcare.dto.PageResponse;
import com.catcare.dto.RescueRecordRequest;
import com.catcare.dto.RescueRecordResponse;
import com.catcare.entity.RescueRecord;
import com.catcare.entity.User;
import com.catcare.service.RescueRecordService;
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
public class RescueRecordController {

    @Autowired
    private RescueRecordService rescueRecordService;

    @PostMapping("/cats/{id}/rescue-records")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<RescueRecordResponse> create(@PathVariable Long id,
                                                    @AuthenticationPrincipal User user,
                                                    @Valid @RequestBody RescueRecordRequest request) {
        RescueRecord record = new RescueRecord();
        record.setType(request.getType());
        record.setDescription(request.getDescription());
        record.setPhotos(request.getPhotos());
        RescueRecord saved = rescueRecordService.createRescueRecord(id, record, user);
        return ApiResponse.success(RescueRecordResponse.from(saved));
    }

    @GetMapping("/rescue-records/me")
    public ApiResponse<PageResponse<RescueRecordResponse>> myRecords(@AuthenticationPrincipal User user,
                                                                     @RequestParam(defaultValue = "0") int page,
                                                                     @RequestParam(defaultValue = "10") int size) {
        IPage<RescueRecord> data = rescueRecordService.getUserRecords(user.getId(), page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, RescueRecordResponse::from));
    }

    @GetMapping("/cats/{id}/rescue-records")
    public ApiResponse<PageResponse<RescueRecordResponse>> catRecords(@PathVariable Long id,
                                                                      @RequestParam(defaultValue = "0") int page,
                                                                      @RequestParam(defaultValue = "10") int size) {
        IPage<RescueRecord> data = rescueRecordService.getCatRecords(id, page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, RescueRecordResponse::from));
    }
}
