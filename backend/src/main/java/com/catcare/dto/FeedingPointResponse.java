package com.catcare.dto;

import com.catcare.entity.FeedingPoint;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FeedingPointResponse {

    private Long id;
    private String name;
    private String location;
    private Double latitude;
    private Double longitude;
    private String description;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FeedingPointResponse from(FeedingPoint point) {
        FeedingPointResponse resp = new FeedingPointResponse();
        resp.setId(point.getId());
        resp.setName(point.getName());
        resp.setLocation(point.getLocation());
        resp.setLatitude(point.getLatitude());
        resp.setLongitude(point.getLongitude());
        resp.setDescription(point.getDescription());
        resp.setCreatedBy(point.getCreatedBy());
        resp.setCreatedAt(point.getCreatedAt());
        resp.setUpdatedAt(point.getUpdatedAt());
        return resp;
    }
}

