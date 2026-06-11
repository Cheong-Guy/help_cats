package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class RegisterRequest {

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @NotBlank
    private String name;

    private String studentId;
    private String department;
    private String phone;
    private String email;
    private String avatar;
    private Boolean willingToHelp = false;
}
