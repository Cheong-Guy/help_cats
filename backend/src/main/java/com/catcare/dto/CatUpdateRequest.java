package com.catcare.dto;

import com.catcare.entity.Cat;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CatUpdateRequest {

    private String name;
    @NotNull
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
}
