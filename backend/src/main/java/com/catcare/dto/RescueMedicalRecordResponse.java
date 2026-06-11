package com.catcare.dto;

import com.catcare.entity.RescueMedicalRecord;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RescueMedicalRecordResponse {

    private Long id;
    private Long taskId;
    private Long catId;
    private String vetHospital;
    private String diagnosis;
    private String treatment;
    private LocalDateTime recordTime;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static RescueMedicalRecordResponse from(RescueMedicalRecord record) {
        RescueMedicalRecordResponse resp = new RescueMedicalRecordResponse();
        resp.setId(record.getId());
        resp.setTaskId(record.getTaskId());
        resp.setCatId(record.getCatId());
        resp.setVetHospital(record.getVetHospital());
        resp.setDiagnosis(record.getDiagnosis());
        resp.setTreatment(record.getTreatment());
        resp.setRecordTime(record.getRecordTime());
        resp.setCreatedBy(record.getCreatedBy());
        resp.setCreatedAt(record.getCreatedAt());
        resp.setUpdatedAt(record.getUpdatedAt());
        return resp;
    }
}

