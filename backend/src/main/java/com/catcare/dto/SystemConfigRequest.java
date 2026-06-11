package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class SystemConfigRequest {

    @NotBlank(message = "Config key is required")
    @Size(max = 100, message = "Config key is too long")
    private String configKey;

    @Size(max = 500, message = "Config value is too long")
    private String configValue;

    @Size(max = 255, message = "Description is too long")
    private String description;
}

