package com.catcare.dto;

import com.catcare.entity.Announcement;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnnouncementResponse {

    private Long id;
    private String title;
    private String content;
    private Long authorId;
    private Boolean pinned;
    private Integer views;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static AnnouncementResponse from(Announcement announcement) {
        AnnouncementResponse resp = new AnnouncementResponse();
        resp.setId(announcement.getId());
        resp.setTitle(announcement.getTitle());
        resp.setContent(announcement.getContent());
        resp.setAuthorId(announcement.getAuthorId());
        resp.setPinned(announcement.getPinned());
        resp.setViews(announcement.getViews());
        resp.setCreatedAt(announcement.getCreatedAt());
        resp.setUpdatedAt(announcement.getUpdatedAt());
        return resp;
    }
}
