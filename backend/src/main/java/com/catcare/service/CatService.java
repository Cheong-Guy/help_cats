package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catcare.entity.Cat;
import com.catcare.entity.CatPhoto;
import com.catcare.entity.CatReport;
import com.catcare.entity.User;
import com.catcare.mapper.CatMapper;
import com.catcare.mapper.CatPhotoMapper;
import com.catcare.mapper.CatReportMapper;
import com.catcare.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class CatService {

    @Autowired
    private CatMapper catMapper;

    @Autowired
    private CatPhotoMapper catPhotoMapper;

    @Autowired
    private CatReportMapper catReportMapper;

    @Autowired
    private UserMapper userMapper;

    @CacheEvict(cacheNames = {"catsList", "dashboardCats"}, allEntries = true)
    public Cat reportCat(Cat cat, CatReport catReport, User reporter) {
        cat.setReporterId(reporter.getId());
        cat.setStatus(Cat.CatStatus.NORMAL);
        catMapper.insert(cat);

        catReport.setCatId(cat.getId());
        catReport.setReporterId(reporter.getId());
        catReportMapper.insert(catReport);

        return cat;
    }

    @CacheEvict(cacheNames = {"catsList", "dashboardCats"}, allEntries = true)
    public CatReport approveCatReport(Long reportId) {
        CatReport report = getCatReportById(reportId);

        if (report.getStatus() != CatReport.ReportStatus.PENDING) {
            throw new RuntimeException("Report has already been reviewed");
        }

        User reviewer = getCurrentUser();
        if (reviewer == null) {
            throw new RuntimeException("Current user not found");
        }

        report.setStatus(CatReport.ReportStatus.APPROVED);
        report.setReviewedAt(LocalDateTime.now());
        report.setReviewerId(reviewer.getId());
        catReportMapper.updateById(report);

        Cat cat = getCatById(report.getCatId());
        cat.setStatus(Cat.CatStatus.NORMAL);
        catMapper.updateById(cat);
        return report;
    }

    @CacheEvict(cacheNames = {"catsList", "dashboardCats"}, allEntries = true)
    public CatReport rejectCatReport(Long reportId, String rejectionReason) {
        CatReport report = getCatReportById(reportId);

        if (report.getStatus() != CatReport.ReportStatus.PENDING) {
            throw new RuntimeException("Report has already been reviewed");
        }

        User reviewer = getCurrentUser();
        if (reviewer == null) {
            throw new RuntimeException("Current user not found");
        }

        report.setStatus(CatReport.ReportStatus.REJECTED);
        report.setRejectionReason(rejectionReason);
        report.setReviewedAt(LocalDateTime.now());
        report.setReviewerId(reviewer.getId());
        catReportMapper.updateById(report);

        return report;
    }

    @Cacheable(
        cacheNames = "catsList",
        key = "T(java.lang.String).valueOf(#status) + ':' + (#location == null ? '' : #location.trim()) + ':' + #page + ':' + #size"
    )
    public IPage<Cat> listApprovedCats(Cat.CatStatus status, String location, int page, int size) {
        List<Long> approvedCatIds = catReportMapper.selectList(
                new LambdaQueryWrapper<CatReport>()
                    .eq(CatReport::getStatus, CatReport.ReportStatus.APPROVED)
                    .select(CatReport::getCatId)
            ).stream()
            .map(CatReport::getCatId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());

        Page<Cat> mpPage = new Page<>(page + 1L, size);
        if (approvedCatIds.isEmpty()) {
            mpPage.setRecords(Collections.emptyList());
            mpPage.setTotal(0);
            return mpPage;
        }

        LambdaQueryWrapper<Cat> wrapper = new LambdaQueryWrapper<Cat>()
            .in(Cat::getId, approvedCatIds)
            .orderByDesc(Cat::getCreatedAt);

        if (status != null) {
            wrapper.eq(Cat::getStatus, status);
        }
        if (location != null && !location.isBlank()) {
            wrapper.like(Cat::getLocation, location.trim());
        }

        return catMapper.selectPage(mpPage, wrapper);
    }

    public Cat getApprovedCatById(Long id) {
        Cat cat = getCatById(id);
        CatReport report = catReportMapper.selectOne(
            new LambdaQueryWrapper<CatReport>()
                .eq(CatReport::getCatId, id)
                .last("LIMIT 1")
        );

        if (report == null || report.getStatus() != CatReport.ReportStatus.APPROVED) {
            throw new RuntimeException("Cat profile is not approved");
        }

        return cat;
    }

    public Cat getCatById(Long id) {
        Cat cat = catMapper.selectById(id);
        if (cat == null) {
            throw new RuntimeException("Cat not found");
        }
        return cat;
    }

    public List<Cat> getUserReportedCats(Long userId) {
        return catMapper.selectList(new LambdaQueryWrapper<Cat>().eq(Cat::getReporterId, userId));
    }

    @CacheEvict(cacheNames = {"catsList", "dashboardCats"}, allEntries = true)
    public Cat updateCat(Long catId, Cat catDetails) {
        Cat cat = getCatById(catId);

        cat.setName(catDetails.getName());
        cat.setStatus(catDetails.getStatus());
        cat.setGender(catDetails.getGender());
        cat.setAge(catDetails.getAge());
        cat.setColor(catDetails.getColor());
        cat.setBreed(catDetails.getBreed());
        cat.setDescription(catDetails.getDescription());
        cat.setLocation(catDetails.getLocation());
        cat.setLatitude(catDetails.getLatitude());
        cat.setLongitude(catDetails.getLongitude());
        cat.setNeutered(catDetails.getNeutered());
        cat.setHealthy(catDetails.getHealthy());
        cat.setFriendly(catDetails.getFriendly());
        cat.setPhotoUrl(catDetails.getPhotoUrl());

        catMapper.updateById(cat);
        return cat;
    }

    public void addPhotos(Long catId, List<String> urls) {
        getCatById(catId);
        for (String url : urls) {
            CatPhoto photo = new CatPhoto();
            photo.setCatId(catId);
            photo.setPhotoUrl(url);
            catPhotoMapper.insert(photo);
        }
    }

    public IPage<CatReport> getReportsByReporter(Long reporterId, int page, int size) {
        Page<CatReport> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<CatReport> wrapper = new LambdaQueryWrapper<CatReport>()
            .eq(CatReport::getReporterId, reporterId)
            .orderByDesc(CatReport::getCreatedAt);
        return catReportMapper.selectPage(mpPage, wrapper);
    }

    public IPage<CatReport> getReports(CatReport.ReportStatus status, int page, int size) {
        Page<CatReport> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<CatReport> wrapper = new LambdaQueryWrapper<CatReport>()
            .orderByDesc(CatReport::getCreatedAt);
        if (status != null) {
            wrapper.eq(CatReport::getStatus, status);
        }
        return catReportMapper.selectPage(mpPage, wrapper);
    }

    private CatReport getCatReportById(Long id) {
        CatReport report = catReportMapper.selectById(id);
        if (report == null) {
            throw new RuntimeException("Cat report not found");
        }
        return report;
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof User) {
            return (User) principal;
        }
        if (principal instanceof org.springframework.security.core.userdetails.User) {
            String username = ((org.springframework.security.core.userdetails.User) principal).getUsername();
            return userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username).last("LIMIT 1")
            );
        }
        return null;
    }
}
