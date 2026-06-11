package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catcare.entity.AdoptionApplication;
import com.catcare.entity.AdoptionPost;
import com.catcare.entity.AdoptionReview;
import com.catcare.entity.Cat;
import com.catcare.entity.User;
import com.catcare.mapper.AdoptionApplicationMapper;
import com.catcare.mapper.AdoptionPostMapper;
import com.catcare.mapper.AdoptionReviewMapper;
import com.catcare.mapper.CatMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdoptionServiceTest {

    @Mock
    private AdoptionPostMapper adoptionPostMapper;
    @Mock
    private AdoptionApplicationMapper adoptionApplicationMapper;
    @Mock
    private AdoptionReviewMapper adoptionReviewMapper;
    @Mock
    private CatMapper catMapper;

    @InjectMocks
    private AdoptionService adoptionService;

    @Test
    void reviewApplicationApprovedShouldClosePostAndAdoptCat() {
        AdoptionApplication application = new AdoptionApplication();
        application.setId(10L);
        application.setPostId(11L);
        application.setStatus(AdoptionApplication.ApplicationStatus.PENDING);

        AdoptionPost post = new AdoptionPost();
        post.setId(11L);
        post.setCatId(12L);
        post.setStatus(AdoptionPost.PostStatus.PUBLISHED);

        Cat cat = new Cat();
        cat.setId(12L);
        cat.setStatus(Cat.CatStatus.NORMAL);

        AdoptionApplication otherPending = new AdoptionApplication();
        otherPending.setId(20L);
        otherPending.setPostId(11L);
        otherPending.setStatus(AdoptionApplication.ApplicationStatus.PENDING);

        User reviewer = new User();
        reviewer.setId(100L);
        reviewer.setRole(User.Role.ADMIN);

        when(adoptionApplicationMapper.selectById(10L)).thenReturn(application);
        when(adoptionPostMapper.selectById(11L)).thenReturn(post);
        when(catMapper.selectById(12L)).thenReturn(cat);
        when(adoptionApplicationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(otherPending));

        AdoptionReview review = adoptionService.reviewApplication(
            10L,
            reviewer,
            AdoptionReview.Decision.APPROVED,
            "ok"
        );

        assertEquals(AdoptionReview.Decision.APPROVED, review.getDecision());
        assertEquals(AdoptionApplication.ApplicationStatus.APPROVED, application.getStatus());
        assertEquals(AdoptionPost.PostStatus.CLOSED, post.getStatus());
        assertEquals(Cat.CatStatus.ADOPTED, cat.getStatus());
        assertEquals(AdoptionApplication.ApplicationStatus.REJECTED, otherPending.getStatus());

        verify(adoptionReviewMapper).insert(any(AdoptionReview.class));
        verify(adoptionApplicationMapper).updateById(application);
        verify(adoptionPostMapper).updateById(post);
        verify(catMapper).updateById(cat);
        verify(adoptionApplicationMapper).updateById(otherPending);
    }

    @Test
    void applyShouldRejectDuplicateActiveApplication() {
        AdoptionPost post = new AdoptionPost();
        post.setId(9L);
        post.setStatus(AdoptionPost.PostStatus.PUBLISHED);
        post.setPublisherId(1L);

        User applicant = new User();
        applicant.setId(2L);
        applicant.setRole(User.Role.ADOPTER);

        when(adoptionPostMapper.selectById(9L)).thenReturn(post);
        when(adoptionApplicationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        RuntimeException ex = assertThrows(RuntimeException.class,
            () -> adoptionService.apply(9L, applicant, "reason"));
        assertEquals("You already have an active application for this post", ex.getMessage());
    }

    @Test
    void closePostShouldAllowPublisherOrManagerOnly() {
        AdoptionPost post = new AdoptionPost();
        post.setId(33L);
        post.setPublisherId(6L);
        post.setStatus(AdoptionPost.PostStatus.PUBLISHED);

        User stranger = new User();
        stranger.setId(7L);
        stranger.setRole(User.Role.TEACHER_STUDENT);

        when(adoptionPostMapper.selectById(33L)).thenReturn(post);

        RuntimeException ex = assertThrows(RuntimeException.class,
            () -> adoptionService.closePost(33L, stranger));
        assertEquals("Only publisher or manager can close this post", ex.getMessage());
    }
}
