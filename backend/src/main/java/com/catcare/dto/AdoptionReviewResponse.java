package com.catcare.dto;

import com.catcare.entity.AdoptionReview;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdoptionReviewResponse {

    private Long id;
    private Long applicationId;
    private Long reviewerId;
    private AdoptionReview.Decision decision;
    private String comment;
    private LocalDateTime reviewTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static AdoptionReviewResponse from(AdoptionReview review) {
        AdoptionReviewResponse resp = new AdoptionReviewResponse();
        resp.setId(review.getId());
        resp.setApplicationId(review.getApplicationId());
        resp.setReviewerId(review.getReviewerId());
        resp.setDecision(review.getDecision());
        resp.setComment(review.getComment());
        resp.setReviewTime(review.getReviewTime());
        resp.setCreatedAt(review.getCreatedAt());
        resp.setUpdatedAt(review.getUpdatedAt());
        return resp;
    }
}

