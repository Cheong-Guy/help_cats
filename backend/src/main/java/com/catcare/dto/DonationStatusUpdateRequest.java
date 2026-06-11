package com.catcare.dto;

import com.catcare.entity.Donation;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class DonationStatusUpdateRequest {

    @NotNull
    private Donation.DonationStatus status;
}
