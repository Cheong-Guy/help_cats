package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catcare.entity.AdoptionApplication;
import com.catcare.entity.AdoptionPost;
import com.catcare.entity.AdoptionReview;
import com.catcare.entity.Cat;
import com.catcare.entity.User;
import com.catcare.mapper.AdoptionApplicationMapper;
import com.catcare.mapper.AdoptionPostMapper;
import com.catcare.mapper.AdoptionReviewMapper;
import com.catcare.mapper.CatMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class AdoptionService {

    @Autowired
    private AdoptionPostMapper adoptionPostMapper;

    @Autowired
    private AdoptionApplicationMapper adoptionApplicationMapper;

    @Autowired
    private AdoptionReviewMapper adoptionReviewMapper;

    @Autowired
    private CatMapper catMapper;

    @CacheEvict(cacheNames = {"dashboardAdoption", "dashboardCats"}, allEntries = true)
    public AdoptionPost createPost(Long catId, String title, String content, User publisher) {
        Cat cat = catMapper.selectById(catId);
        if (cat == null) {
            throw new RuntimeException("Cat not found");
        }
        if (cat.getStatus() == Cat.CatStatus.ADOPTED) {
            throw new RuntimeException("This cat is already adopted");
        }

        AdoptionPost post = new AdoptionPost();
        post.setCatId(catId);
        post.setTitle(title);
        post.setContent(content);
        post.setStatus(AdoptionPost.PostStatus.PUBLISHED);
        post.setPublisherId(publisher.getId());
        post.setPublishTime(LocalDateTime.now());
        adoptionPostMapper.insert(post);
        return post;
    }

    public IPage<AdoptionPost> listPosts(AdoptionPost.PostStatus status, int page, int size) {
        Page<AdoptionPost> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<AdoptionPost> wrapper = new LambdaQueryWrapper<AdoptionPost>()
            .orderByDesc(AdoptionPost::getPublishTime)
            .orderByDesc(AdoptionPost::getCreatedAt);
        if (status != null) {
            wrapper.eq(AdoptionPost::getStatus, status);
        }
        return adoptionPostMapper.selectPage(mpPage, wrapper);
    }

    @CacheEvict(cacheNames = {"dashboardAdoption"}, allEntries = true)
    public AdoptionApplication apply(Long postId, User applicant, String reason) {
        AdoptionPost post = getPostById(postId);
        if (post.getStatus() != AdoptionPost.PostStatus.PUBLISHED) {
            throw new RuntimeException("Adoption post is closed");
        }
        if (Objects.equals(post.getPublisherId(), applicant.getId())) {
            throw new RuntimeException("Publisher cannot apply this post");
        }

        Long existingCount = adoptionApplicationMapper.selectCount(
            new LambdaQueryWrapper<AdoptionApplication>()
                .eq(AdoptionApplication::getPostId, postId)
                .eq(AdoptionApplication::getApplicantId, applicant.getId())
                .in(AdoptionApplication::getStatus,
                    AdoptionApplication.ApplicationStatus.PENDING,
                    AdoptionApplication.ApplicationStatus.APPROVED)
        );
        if (existingCount != null && existingCount > 0) {
            throw new RuntimeException("You already have an active application for this post");
        }

        AdoptionApplication application = new AdoptionApplication();
        application.setPostId(postId);
        application.setApplicantId(applicant.getId());
        application.setReason(reason);
        application.setStatus(AdoptionApplication.ApplicationStatus.PENDING);
        adoptionApplicationMapper.insert(application);
        return application;
    }

    public IPage<AdoptionApplication> listMyApplications(Long applicantId, int page, int size) {
        Page<AdoptionApplication> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<AdoptionApplication> wrapper = new LambdaQueryWrapper<AdoptionApplication>()
            .eq(AdoptionApplication::getApplicantId, applicantId)
            .orderByDesc(AdoptionApplication::getCreatedAt);
        return adoptionApplicationMapper.selectPage(mpPage, wrapper);
    }

    public IPage<AdoptionApplication> listApplications(Long postId,
                                                       AdoptionApplication.ApplicationStatus status,
                                                       int page,
                                                       int size) {
        Page<AdoptionApplication> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<AdoptionApplication> wrapper = new LambdaQueryWrapper<AdoptionApplication>()
            .orderByDesc(AdoptionApplication::getCreatedAt);
        if (postId != null) {
            wrapper.eq(AdoptionApplication::getPostId, postId);
        }
        if (status != null) {
            wrapper.eq(AdoptionApplication::getStatus, status);
        }
        return adoptionApplicationMapper.selectPage(mpPage, wrapper);
    }

    public List<AdoptionReview> listReviews(Long applicationId) {
        LambdaQueryWrapper<AdoptionReview> wrapper = new LambdaQueryWrapper<AdoptionReview>()
            .orderByDesc(AdoptionReview::getReviewTime)
            .orderByDesc(AdoptionReview::getCreatedAt);
        if (applicationId != null) {
            wrapper.eq(AdoptionReview::getApplicationId, applicationId);
        }
        return adoptionReviewMapper.selectList(wrapper);
    }

    @CacheEvict(cacheNames = {"dashboardAdoption"}, allEntries = true)
    public AdoptionPost closePost(Long postId, User operator) {
        AdoptionPost post = getPostById(postId);
        boolean isPublisher = Objects.equals(post.getPublisherId(), operator.getId());
        boolean isManager = operator.getRole() == User.Role.ADMIN || operator.getRole() == User.Role.VOLUNTEER;
        if (!isPublisher && !isManager) {
            throw new RuntimeException("Only publisher or manager can close this post");
        }
        post.setStatus(AdoptionPost.PostStatus.CLOSED);
        adoptionPostMapper.updateById(post);
        return post;
    }

    @CacheEvict(cacheNames = {"dashboardAdoption", "dashboardCats", "catsList"}, allEntries = true)
    public AdoptionReview reviewApplication(Long applicationId,
                                            User reviewer,
                                            AdoptionReview.Decision decision,
                                            String comment) {
        AdoptionApplication application = getApplicationById(applicationId);
        if (application.getStatus() != AdoptionApplication.ApplicationStatus.PENDING) {
            throw new RuntimeException("Application has already been reviewed");
        }

        AdoptionReview review = new AdoptionReview();
        review.setApplicationId(applicationId);
        review.setReviewerId(reviewer.getId());
        review.setDecision(decision);
        review.setComment(comment);
        review.setReviewTime(LocalDateTime.now());
        adoptionReviewMapper.insert(review);

        if (decision == AdoptionReview.Decision.APPROVED) {
            application.setStatus(AdoptionApplication.ApplicationStatus.APPROVED);
            adoptionApplicationMapper.updateById(application);

            AdoptionPost post = getPostById(application.getPostId());
            post.setStatus(AdoptionPost.PostStatus.CLOSED);
            adoptionPostMapper.updateById(post);

            Cat cat = catMapper.selectById(post.getCatId());
            if (cat != null) {
                cat.setStatus(Cat.CatStatus.ADOPTED);
                catMapper.updateById(cat);
            }

            List<AdoptionApplication> others = adoptionApplicationMapper.selectList(
                new LambdaQueryWrapper<AdoptionApplication>()
                    .eq(AdoptionApplication::getPostId, post.getId())
                    .eq(AdoptionApplication::getStatus, AdoptionApplication.ApplicationStatus.PENDING)
                    .ne(AdoptionApplication::getId, applicationId)
            );
            for (AdoptionApplication other : others) {
                other.setStatus(AdoptionApplication.ApplicationStatus.REJECTED);
                adoptionApplicationMapper.updateById(other);
            }
        } else {
            application.setStatus(AdoptionApplication.ApplicationStatus.REJECTED);
            adoptionApplicationMapper.updateById(application);
        }

        return review;
    }

    private AdoptionPost getPostById(Long id) {
        AdoptionPost post = adoptionPostMapper.selectById(id);
        if (post == null) {
            throw new RuntimeException("Adoption post not found");
        }
        return post;
    }

    private AdoptionApplication getApplicationById(Long id) {
        AdoptionApplication application = adoptionApplicationMapper.selectById(id);
        if (application == null) {
            throw new RuntimeException("Adoption application not found");
        }
        return application;
    }
}

