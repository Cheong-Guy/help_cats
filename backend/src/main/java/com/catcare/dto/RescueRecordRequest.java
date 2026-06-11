package com.catcare.dto;

import com.catcare.entity.RescueRecord;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class RescueRecordRequest {

    @NotNull
    private RescueRecord.RecordType type;
    private String description;
    private List<String> photos;
}
