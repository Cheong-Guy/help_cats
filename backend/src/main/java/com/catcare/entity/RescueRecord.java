package com.catcare.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName(value = "rescue_records", autoResultMap = true)
public class RescueRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long catId;
    private Long userId;
    private RecordType type;
    private String description;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> photos;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    public enum RecordType {
        FEEDING,
        MEDICAL,
        OTHER
    }
}
