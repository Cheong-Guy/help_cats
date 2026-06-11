package com.catcare.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("cat_photos")
public class CatPhoto {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long catId;
    private String photoUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime uploadedAt;
}
