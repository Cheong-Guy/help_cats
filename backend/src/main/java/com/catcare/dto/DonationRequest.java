package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class DonationRequest {

    @NotBlank
    private String donorName;

    @NotBlank
    private String donorPhone;

    @NotBlank
    private String itemType;

    @NotNull
    private Integer quantity;

    private String unit;
    private String deliveryLocation;
    private String note;
}
