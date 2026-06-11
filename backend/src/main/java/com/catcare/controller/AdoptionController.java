package com.catcare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.catcare.dto.AdoptionApplicationRequest;
import com.catcare.dto.AdoptionApplicationResponse;
import com.catcare.dto.AdoptionPostRequest;
import com.catcare.dto.AdoptionPostResponse;
import com.catcare.dto.AdoptionReviewRequest;
import com.catcare.dto.AdoptionReviewResponse;
import com.catcare.dto.ApiResponse;
import com.catcare.dto.PageResponse;
import com.catcare.entity.AdoptionApplication;
import com.catcare.entity.AdoptionPost;
import com.catcare.entity.AdoptionReview;
import com.catcare.entity.User;
import com.catcare.service.AdoptionService;
import com.catcare.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/adoption")
@Validated
public class AdoptionController {

    @Autowired
    private AdoptionService adoptionService;

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping("/posts")
    public ApiResponse<PageResponse<AdoptionPostResponse>> listPosts(
        @RequestParam(required = false) AdoptionPost.PostStatus status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
        IPage<AdoptionPost> data = adoptionService.listPosts(status, page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, AdoptionPostResponse::from));
    }

    @PostMapping("/posts")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<AdoptionPostResponse> createPost(@AuthenticationPrincipal User user,
                                                        @Valid @RequestBody AdoptionPostRequest request,
                                                        HttpServletRequest httpRequest) {
        AdoptionPost post = adoptionService.createPost(
            request.getCatId(),
            request.getTitle(),
            request.getContent(),
            user
        );
        operationLogService.log(
            user.getId(),
            "ADOPTION",
            "CREATE_POST",
            "postId=" + post.getId() + ", catId=" + post.getCatId(),
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(AdoptionPostResponse.from(post));
    }

    @PutMapping("/posts/{id}/close")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<AdoptionPostResponse> closePost(@PathVariable Long id,
                                                       @AuthenticationPrincipal User user,
                                                       HttpServletRequest httpRequest) {
        AdoptionPost post = adoptionService.closePost(id, user);
        operationLogService.log(
            user.getId(),
            "ADOPTION",
            "CLOSE_POST",
            "postId=" + id,
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(AdoptionPostResponse.from(post));
    }

    @PostMapping("/posts/{id}/apply")
    @PreAuthorize("hasAnyRole('ADOPTER','TEACHER_STUDENT')")
    public ApiResponse<AdoptionApplicationResponse> apply(@PathVariable Long id,
                                                          @AuthenticationPrincipal User user,
                                                          @Valid @RequestBody AdoptionApplicationRequest request,
                                                          HttpServletRequest httpRequest) {
        AdoptionApplication application = adoptionService.apply(id, user, request.getReason());
        operationLogService.log(
            user.getId(),
            "ADOPTION",
            "APPLY",
            "applicationId=" + application.getId() + ", postId=" + id,
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(AdoptionApplicationResponse.from(application));
    }

    @GetMapping("/applications/me")
    public ApiResponse<PageResponse<AdoptionApplicationResponse>> myApplications(
        @AuthenticationPrincipal User user,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
        IPage<AdoptionApplication> data = adoptionService.listMyApplications(user.getId(), page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, AdoptionApplicationResponse::from));
    }

    @GetMapping("/applications")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<PageResponse<AdoptionApplicationResponse>> listApplications(
        @RequestParam(required = false) Long postId,
        @RequestParam(required = false) AdoptionApplication.ApplicationStatus status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
        IPage<AdoptionApplication> data = adoptionService.listApplications(postId, status, page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, AdoptionApplicationResponse::from));
    }

    @PostMapping("/applications/{id}/review")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<AdoptionReviewResponse> reviewApplication(
        @PathVariable Long id,
        @AuthenticationPrincipal User user,
        @Valid @RequestBody AdoptionReviewRequest request,
        HttpServletRequest httpRequest) {
        AdoptionReview review = adoptionService.reviewApplication(id, user, request.getDecision(), request.getComment());
        operationLogService.log(
            user.getId(),
            "ADOPTION",
            "REVIEW_APPLICATION",
            "applicationId=" + id + ", decision=" + request.getDecision(),
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(AdoptionReviewResponse.from(review));
    }

    @GetMapping("/reviews")
    public ApiResponse<List<AdoptionReviewResponse>> reviews(@RequestParam(required = false) Long applicationId) {
        List<AdoptionReviewResponse> responses = adoptionService.listReviews(applicationId)
            .stream()
            .map(AdoptionReviewResponse::from)
            .collect(Collectors.toList());
        return ApiResponse.success(responses);
    }
}
