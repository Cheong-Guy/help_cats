package com.catcare.dto;

import com.catcare.entity.FeedingRecord;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FeedingRecordResponse {

    private Long id;
    private Long taskId;
    private Long catId;
    private Long operatorId;
    private String foodType;
    private BigDecimal quantity;
    private String note;
    private String photos;
    private LocalDateTime recordTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FeedingRecordResponse from(FeedingRecord record) {
        FeedingRecordResponse resp = new FeedingRecordResponse();
        resp.setId(record.getId());
        resp.setTaskId(record.getTaskId());
        resp.setCatId(record.getCatId());
        resp.setOperatorId(record.getOperatorId());
        resp.setFoodType(record.getFoodType());
        resp.setQuantity(record.getQuantity());
        resp.setNote(record.getNote());
        resp.setPhotos(record.getPhotos());
        resp.setRecordTime(record.getRecordTime());
        resp.setCreatedAt(record.getCreatedAt());
        resp.setUpdatedAt(record.getUpdatedAt());
        return resp;
    }
}

