package com.catcare.dto;

import com.catcare.entity.AdoptionApplication;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdoptionApplicationResponse {

    private Long id;
    private Long postId;
    private Long applicantId;
    private String reason;
    private AdoptionApplication.ApplicationStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static AdoptionApplicationResponse from(AdoptionApplication application) {
        AdoptionApplicationResponse resp = new AdoptionApplicationResponse();
        resp.setId(application.getId());
        resp.setPostId(application.getPostId());
        resp.setApplicantId(application.getApplicantId());
        resp.setReason(application.getReason());
        resp.setStatus(application.getStatus());
        resp.setCreatedAt(application.getCreatedAt());
        resp.setUpdatedAt(application.getUpdatedAt());
        return resp;
    }
}

