package com.catcare.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("cat_reports")
public class CatReport {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long catId;
    private Long reporterId;
    private ReportStatus status = ReportStatus.PENDING;
    private String rejectionReason;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    private LocalDateTime reviewedAt;
    private Long reviewerId;

    public enum ReportStatus {
        PENDING,
        APPROVED,
        REJECTED
    }
}
