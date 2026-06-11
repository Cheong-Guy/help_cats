package com.catcare.dto;

import com.catcare.entity.Cat;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class CatReportRequest {

    private String name;

    @NotNull
    private Cat.Gender gender;

    private String age;
    private String color;
    private String breed;
    private String description;

    @NotBlank
    private String location;

    private Double latitude;
    private Double longitude;
    private Boolean neutered = false;
    private Boolean healthy = true;
    private Boolean friendly = true;
    private String photoUrl;
}
