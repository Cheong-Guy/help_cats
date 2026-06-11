package com.catcare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.catcare.dto.ApiResponse;
import com.catcare.dto.CommentRequest;
import com.catcare.dto.CommentResponse;
import com.catcare.dto.PageResponse;
import com.catcare.entity.Comment;
import com.catcare.entity.User;
import com.catcare.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import javax.validation.Valid;

@RestController
@Validated
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/cats/{id}/comments")
    public ApiResponse<CommentResponse> add(@PathVariable Long id,
                                            @AuthenticationPrincipal User user,
                                            @Valid @RequestBody CommentRequest request) {
        Comment comment = commentService.addComment(id, request.getContent(), request.getParentId(), user);
        return ApiResponse.success(CommentResponse.from(comment));
    }

    @GetMapping("/cats/{id}/comments")
    public ApiResponse<PageResponse<CommentResponse>> list(@PathVariable Long id,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "10") int size) {
        IPage<Comment> data = commentService.listByCat(id, page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, CommentResponse::from));
    }

    @PostMapping("/comments/{id}/reply")
    public ApiResponse<CommentResponse> reply(@PathVariable Long id,
                                              @AuthenticationPrincipal User user,
                                              @Valid @RequestBody CommentRequest request) {
        Comment comment = commentService.reply(id, request.getContent(), user);
        return ApiResponse.success(CommentResponse.from(comment));
    }

    @PostMapping("/comments/{id}/like")
    public ApiResponse<CommentResponse> like(@PathVariable Long id, @AuthenticationPrincipal User user) {
        Comment comment = commentService.like(id, user);
        return ApiResponse.success(CommentResponse.from(comment));
    }

    @DeleteMapping("/comments/{id}/like")
    public ApiResponse<CommentResponse> unlike(@PathVariable Long id, @AuthenticationPrincipal User user) {
        Comment comment = commentService.unlike(id, user);
        return ApiResponse.success(CommentResponse.from(comment));
    }
}
