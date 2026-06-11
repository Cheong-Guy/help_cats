package com.catcare.dto;

import com.catcare.entity.InventoryItem;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InventoryItemResponse {

    private Long id;
    private String name;
    private String category;
    private String unit;
    private BigDecimal quantity;
    private BigDecimal warningLine;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static InventoryItemResponse from(InventoryItem item) {
        InventoryItemResponse resp = new InventoryItemResponse();
        resp.setId(item.getId());
        resp.setName(item.getName());
        resp.setCategory(item.getCategory());
        resp.setUnit(item.getUnit());
        resp.setQuantity(item.getQuantity());
        resp.setWarningLine(item.getWarningLine());
        resp.setCreatedAt(item.getCreatedAt());
        resp.setUpdatedAt(item.getUpdatedAt());
        return resp;
    }
}

