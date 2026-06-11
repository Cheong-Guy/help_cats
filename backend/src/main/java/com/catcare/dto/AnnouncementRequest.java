package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class AnnouncementRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String content;

    private Boolean pinned = false;
}
