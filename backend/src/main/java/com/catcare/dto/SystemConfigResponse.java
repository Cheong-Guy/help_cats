package com.catcare.dto;

import com.catcare.entity.SystemConfig;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SystemConfigResponse {

    private Long id;
    private String configKey;
    private String configValue;
    private String description;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static SystemConfigResponse from(SystemConfig config) {
        SystemConfigResponse resp = new SystemConfigResponse();
        resp.setId(config.getId());
        resp.setConfigKey(config.getConfigKey());
        resp.setConfigValue(config.getConfigValue());
        resp.setDescription(config.getDescription());
        resp.setUpdatedBy(config.getUpdatedBy());
        resp.setCreatedAt(config.getCreatedAt());
        resp.setUpdatedAt(config.getUpdatedAt());
        return resp;
    }
}

