package com.catcare.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("adoption_post")
public class AdoptionPost {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long catId;
    private String title;
    private String content;
    private PostStatus status = PostStatus.PUBLISHED;

    @TableField("publisher_id")
    private Long publisherId;

    private LocalDateTime publishTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    public enum PostStatus {
        PUBLISHED,
        CLOSED
    }
}
