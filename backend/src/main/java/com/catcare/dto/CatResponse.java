package com.catcare.dto;

import com.catcare.entity.Cat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CatResponse {

    private Long id;
    private String name;
    private Cat.CatStatus status;
    private Cat.Gender gender;
    private String age;
    private String color;
    private String breed;
    private String description;
    private String location;
    private Double latitude;
    private Double longitude;
    private Boolean neutered;
    private Boolean healthy;
    private Boolean friendly;
    private String photoUrl;
    private Long reporterId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CatResponse from(Cat cat) {
        CatResponse resp = new CatResponse();
        resp.setId(cat.getId());
        resp.setName(cat.getName());
        resp.setStatus(cat.getStatus());
        resp.setGender(cat.getGender());
        resp.setAge(cat.getAge());
        resp.setColor(cat.getColor());
        resp.setBreed(cat.getBreed());
        resp.setDescription(cat.getDescription());
        resp.setLocation(cat.getLocation());
        resp.setLatitude(cat.getLatitude());
        resp.setLongitude(cat.getLongitude());
        resp.setNeutered(cat.getNeutered());
        resp.setHealthy(cat.getHealthy());
        resp.setFriendly(cat.getFriendly());
        resp.setPhotoUrl(cat.getPhotoUrl());
        resp.setReporterId(cat.getReporterId());
        resp.setCreatedAt(cat.getCreatedAt());
        resp.setUpdatedAt(cat.getUpdatedAt());
        return resp;
    }
}
