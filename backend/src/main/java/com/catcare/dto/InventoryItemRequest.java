package com.catcare.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
public class InventoryItemRequest {

    @NotBlank(message = "Item name is required")
    private String name;

    private String category;
    private String unit;
    private BigDecimal quantity;
    private BigDecimal warningLine;
}

