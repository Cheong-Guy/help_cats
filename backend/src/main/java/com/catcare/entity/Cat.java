package com.catcare.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("cats")
public class Cat {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private CatStatus status = CatStatus.NORMAL;
    private Gender gender;
    private String age;
    private String color;
    private String breed;
    private String description;
    private String location;
    private Double latitude;
    private Double longitude;

    @TableField("is_neutered")
    private Boolean neutered = false;

    @TableField("is_healthy")
    private Boolean healthy = true;

    @TableField("is_friendly")
    private Boolean friendly = true;

    private String photoUrl;

    private Long reporterId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    public enum CatStatus {
        NORMAL,
        RESCUED,
        ADOPTED
    }

    public enum Gender {
        MALE,
        FEMALE
    }
}
