package com.catcare.dto;

import com.catcare.entity.RescueRecord;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class RescueRecordResponse {

    private Long id;
    private Long catId;
    private Long userId;
    private RescueRecord.RecordType type;
    private String description;
    private List<String> photos;
    private LocalDateTime createdAt;

    public static RescueRecordResponse from(RescueRecord record) {
        RescueRecordResponse resp = new RescueRecordResponse();
        resp.setId(record.getId());
        resp.setCatId(record.getCatId());
        resp.setUserId(record.getUserId());
        resp.setType(record.getType());
        resp.setDescription(record.getDescription());
        resp.setPhotos(record.getPhotos());
        resp.setCreatedAt(record.getCreatedAt());
        return resp;
    }
}
