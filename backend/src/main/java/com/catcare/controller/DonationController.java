package com.catcare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.catcare.dto.ApiResponse;
import com.catcare.dto.DonationRequest;
import com.catcare.dto.DonationResponse;
import com.catcare.dto.DonationStatusUpdateRequest;
import com.catcare.dto.PageResponse;
import com.catcare.entity.Donation;
import com.catcare.entity.User;
import com.catcare.service.DonationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@Validated
public class DonationController {

    @Autowired
    private DonationService donationService;

    @PostMapping("/donations")
    public ApiResponse<DonationResponse> create(@AuthenticationPrincipal User user,
                                                @Valid @RequestBody DonationRequest request) {
        Donation donation = new Donation();
        donation.setDonorName(request.getDonorName());
        donation.setDonorPhone(request.getDonorPhone());
        donation.setItemType(request.getItemType());
        donation.setQuantity(request.getQuantity());
        donation.setUnit(request.getUnit());
        donation.setDeliveryLocation(request.getDeliveryLocation());
        donation.setNote(request.getNote());
        Donation saved = donationService.createDonation(donation, user);
        return ApiResponse.success(DonationResponse.from(saved));
    }

    @GetMapping("/donations/me")
    public ApiResponse<PageResponse<DonationResponse>> myDonations(@AuthenticationPrincipal User user,
                                                                   @RequestParam(defaultValue = "0") int page,
                                                                   @RequestParam(defaultValue = "10") int size) {
        IPage<Donation> data = donationService.getUserDonations(user.getId(), page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, DonationResponse::from));
    }

    @GetMapping("/admin/donations")
    public ApiResponse<PageResponse<DonationResponse>> listByStatus(
        @RequestParam(required = false) Donation.DonationStatus status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        IPage<Donation> data = status != null
            ? donationService.getDonationsByStatus(status, page, size)
            : donationService.getAll(page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, DonationResponse::from));
    }

    @PutMapping("/admin/donations/{id}/status")
    public ApiResponse<DonationResponse> updateStatus(@PathVariable Long id,
                                                      @Valid @RequestBody DonationStatusUpdateRequest request) {
        Donation updated = donationService.updateStatus(id, request.getStatus());
        return ApiResponse.success(DonationResponse.from(updated));
    }
}
