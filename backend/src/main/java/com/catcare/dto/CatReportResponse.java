package com.catcare.dto;

import com.catcare.entity.CatReport;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CatReportResponse {

    private Long id;
    private Long catId;
    private Long reporterId;
    private CatReport.ReportStatus status;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
    private Long reviewerId;

    public static CatReportResponse from(CatReport report) {
        CatReportResponse resp = new CatReportResponse();
        resp.setId(report.getId());
        resp.setCatId(report.getCatId());
        resp.setReporterId(report.getReporterId());
        resp.setStatus(report.getStatus());
        resp.setRejectionReason(report.getRejectionReason());
        resp.setCreatedAt(report.getCreatedAt());
        resp.setReviewedAt(report.getReviewedAt());
        resp.setReviewerId(report.getReviewerId());
        return resp;
    }
}
