package com.catcare.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("donations")
public class Donation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String donorName;
    private String donorPhone;
    private String itemType;
    private Integer quantity;
    private String unit;
    private DonationStatus status = DonationStatus.DONATED;
    private String deliveryLocation;
    private String note;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    public enum DonationStatus {
        DONATED,
        PENDING,
        DELIVERED
    }
}
