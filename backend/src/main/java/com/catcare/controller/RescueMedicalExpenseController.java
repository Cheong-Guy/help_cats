package com.catcare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.catcare.dto.ApiResponse;
import com.catcare.dto.PageResponse;
import com.catcare.dto.RescueExpenseRequest;
import com.catcare.dto.RescueExpenseResponse;
import com.catcare.dto.RescueMedicalRecordRequest;
import com.catcare.dto.RescueMedicalRecordResponse;
import com.catcare.entity.RescueExpense;
import com.catcare.entity.RescueMedicalRecord;
import com.catcare.entity.User;
import com.catcare.service.OperationLogService;
import com.catcare.service.RescueMedicalExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/rescue")
@Validated
public class RescueMedicalExpenseController {

    @Autowired
    private RescueMedicalExpenseService rescueMedicalExpenseService;

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping("/medical-records")
    public ApiResponse<PageResponse<RescueMedicalRecordResponse>> listMedicalRecords(
        @RequestParam(required = false) Long catId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
        IPage<RescueMedicalRecord> data = rescueMedicalExpenseService.listMedicalRecords(catId, page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, RescueMedicalRecordResponse::from));
    }

    @PostMapping("/medical-records")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<RescueMedicalRecordResponse> createMedicalRecord(
        @AuthenticationPrincipal User user,
        @Valid @RequestBody RescueMedicalRecordRequest request,
        HttpServletRequest httpRequest) {
        RescueMedicalRecord record = new RescueMedicalRecord();
        record.setTaskId(request.getTaskId());
        record.setCatId(request.getCatId());
        record.setVetHospital(request.getVetHospital());
        record.setDiagnosis(request.getDiagnosis());
        record.setTreatment(request.getTreatment());
        record.setRecordTime(request.getRecordTime());
        RescueMedicalRecord saved = rescueMedicalExpenseService.createMedicalRecord(record, user);
        operationLogService.log(
            user.getId(),
            "RESCUE",
            "CREATE_MEDICAL_RECORD",
            "recordId=" + saved.getId() + ", catId=" + saved.getCatId(),
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(RescueMedicalRecordResponse.from(saved));
    }

    @GetMapping("/expenses")
    public ApiResponse<PageResponse<RescueExpenseResponse>> listExpenses(
        @RequestParam(required = false) Long catId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
        IPage<RescueExpense> data = rescueMedicalExpenseService.listExpenses(catId, page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, RescueExpenseResponse::from));
    }

    @PostMapping("/expenses")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<RescueExpenseResponse> createExpense(@AuthenticationPrincipal User user,
                                                            @Valid @RequestBody RescueExpenseRequest request,
                                                            HttpServletRequest httpRequest) {
        RescueExpense expense = new RescueExpense();
        expense.setTaskId(request.getTaskId());
        expense.setCatId(request.getCatId());
        expense.setExpenseType(request.getExpenseType());
        expense.setAmount(request.getAmount());
        expense.setPayTime(request.getPayTime());
        expense.setNote(request.getNote());
        RescueExpense saved = rescueMedicalExpenseService.createExpense(expense, user);
        operationLogService.log(
            user.getId(),
            "RESCUE",
            "CREATE_EXPENSE",
            "expenseId=" + saved.getId() + ", amount=" + saved.getAmount(),
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(RescueExpenseResponse.from(saved));
    }
}
