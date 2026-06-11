package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class AdoptionPostRequest {

    @NotNull(message = "Cat id is required")
    private Long catId;

    @NotBlank(message = "Title is required")
    @Size(max = 120, message = "Title is too long")
    private String title;

    @NotBlank(message = "Content is required")
    private String content;
}

