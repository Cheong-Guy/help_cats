package com.catcare.dto;

import com.catcare.entity.Donation;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DonationResponse {

    private Long id;
    private Long userId;
    private String donorName;
    private String donorPhone;
    private String itemType;
    private Integer quantity;
    private String unit;
    private Donation.DonationStatus status;
    private String deliveryLocation;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DonationResponse from(Donation donation) {
        DonationResponse resp = new DonationResponse();
        resp.setId(donation.getId());
        resp.setUserId(donation.getUserId());
        resp.setDonorName(donation.getDonorName());
        resp.setDonorPhone(donation.getDonorPhone());
        resp.setItemType(donation.getItemType());
        resp.setQuantity(donation.getQuantity());
        resp.setUnit(donation.getUnit());
        resp.setStatus(donation.getStatus());
        resp.setDeliveryLocation(donation.getDeliveryLocation());
        resp.setNote(donation.getNote());
        resp.setCreatedAt(donation.getCreatedAt());
        resp.setUpdatedAt(donation.getUpdatedAt());
        return resp;
    }
}
