package com.catcare.dto;

import com.catcare.entity.AdoptionReview;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class AdoptionReviewRequest {

    @NotNull(message = "Decision is required")
    private AdoptionReview.Decision decision;

    @Size(max = 255, message = "Comment is too long")
    private String comment;
}

