package com.catcare.dto;

import com.catcare.entity.OperationLog;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OperationLogResponse {

    private Long id;
    private Long userId;
    private String module;
    private String operation;
    private String detail;
    private String ip;
    private LocalDateTime createdAt;

    public static OperationLogResponse from(OperationLog log) {
        OperationLogResponse resp = new OperationLogResponse();
        resp.setId(log.getId());
        resp.setUserId(log.getUserId());
        resp.setModule(log.getModule());
        resp.setOperation(log.getOperation());
        resp.setDetail(log.getDetail());
        resp.setIp(log.getIp());
        resp.setCreatedAt(log.getCreatedAt());
        return resp;
    }
}

