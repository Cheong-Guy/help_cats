package com.catcare.dto;

import com.catcare.entity.InventoryFlow;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InventoryFlowResponse {

    private Long id;
    private Long itemId;
    private InventoryFlow.FlowType flowType;
    private BigDecimal changeAmount;
    private BigDecimal beforeAmount;
    private BigDecimal afterAmount;
    private String reason;
    private Long operatorId;
    private LocalDateTime createdAt;

    public static InventoryFlowResponse from(InventoryFlow flow) {
        InventoryFlowResponse resp = new InventoryFlowResponse();
        resp.setId(flow.getId());
        resp.setItemId(flow.getItemId());
        resp.setFlowType(flow.getFlowType());
        resp.setChangeAmount(flow.getChangeAmount());
        resp.setBeforeAmount(flow.getBeforeAmount());
        resp.setAfterAmount(flow.getAfterAmount());
        resp.setReason(flow.getReason());
        resp.setOperatorId(flow.getOperatorId());
        resp.setCreatedAt(flow.getCreatedAt());
        return resp;
    }
}

