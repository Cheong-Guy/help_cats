package com.catcare.controller;

import com.catcare.dto.ApiResponse;
import com.catcare.dto.SystemConfigRequest;
import com.catcare.dto.SystemConfigResponse;
import com.catcare.entity.SystemConfig;
import com.catcare.entity.User;
import com.catcare.service.OperationLogService;
import com.catcare.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/system-configs")
@Validated
public class AdminSystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping
    public ApiResponse<List<SystemConfigResponse>> list() {
        List<SystemConfigResponse> data = systemConfigService.listAll()
            .stream()
            .map(SystemConfigResponse::from)
            .collect(Collectors.toList());
        return ApiResponse.success(data);
    }

    @PostMapping
    public ApiResponse<SystemConfigResponse> saveOrUpdate(@AuthenticationPrincipal User user,
                                                          @Valid @RequestBody SystemConfigRequest request,
                                                          HttpServletRequest httpRequest) {
        SystemConfig config = systemConfigService.saveOrUpdate(
            request.getConfigKey(),
            request.getConfigValue(),
            request.getDescription(),
            user
        );
        operationLogService.log(
            user.getId(),
            "SYSTEM",
            "UPSERT_SYSTEM_CONFIG",
            "configKey=" + config.getConfigKey(),
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(SystemConfigResponse.from(config));
    }

    @DeleteMapping
    public ApiResponse<Void> deleteByKey(@AuthenticationPrincipal User user,
                                         @RequestParam String configKey,
                                         HttpServletRequest httpRequest) {
        systemConfigService.deleteByKey(configKey);
        operationLogService.log(
            user.getId(),
            "SYSTEM",
            "DELETE_SYSTEM_CONFIG",
            "configKey=" + configKey,
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success("Deleted", null);
    }
}
