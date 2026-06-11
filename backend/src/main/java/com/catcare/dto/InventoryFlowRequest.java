package com.catcare.dto;

import com.catcare.entity.InventoryFlow;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class InventoryFlowRequest {

    @NotNull(message = "Flow type is required")
    private InventoryFlow.FlowType flowType;

    @NotNull(message = "Change amount is required")
    private BigDecimal changeAmount;

    private String reason;
}

