package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class UpdateProfileRequest {

    @NotBlank
    private String name;

    private String department;
    private String phone;
    private String email;
    private String avatar;
    private Boolean willingToHelp = false;
}
