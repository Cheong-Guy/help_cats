package com.catcare.dto;

import com.catcare.entity.Comment;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentResponse {

    private Long id;
    private Long catId;
    private Long userId;
    private String content;
    private Long parentId;
    private Integer likeCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CommentResponse from(Comment comment) {
        CommentResponse resp = new CommentResponse();
        resp.setId(comment.getId());
        resp.setCatId(comment.getCatId());
        resp.setUserId(comment.getUserId());
        resp.setContent(comment.getContent());
        resp.setParentId(comment.getParentId());
        resp.setLikeCount(comment.getLikeCount());
        resp.setCreatedAt(comment.getCreatedAt());
        resp.setUpdatedAt(comment.getUpdatedAt());
        return resp;
    }
}
