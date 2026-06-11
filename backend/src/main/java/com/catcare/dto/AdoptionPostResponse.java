package com.catcare.dto;

import com.catcare.entity.AdoptionPost;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdoptionPostResponse {

    private Long id;
    private Long catId;
    private String title;
    private String content;
    private AdoptionPost.PostStatus status;
    private Long publisherId;
    private LocalDateTime publishTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static AdoptionPostResponse from(AdoptionPost post) {
        AdoptionPostResponse resp = new AdoptionPostResponse();
        resp.setId(post.getId());
        resp.setCatId(post.getCatId());
        resp.setTitle(post.getTitle());
        resp.setContent(post.getContent());
        resp.setStatus(post.getStatus());
        resp.setPublisherId(post.getPublisherId());
        resp.setPublishTime(post.getPublishTime());
        resp.setCreatedAt(post.getCreatedAt());
        resp.setUpdatedAt(post.getUpdatedAt());
        return resp;
    }
}

