package com.catcare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.catcare.dto.AnnouncementRequest;
import com.catcare.dto.AnnouncementResponse;
import com.catcare.dto.ApiResponse;
import com.catcare.dto.PageResponse;
import com.catcare.entity.Announcement;
import com.catcare.entity.User;
import com.catcare.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import javax.validation.Valid;

@RestController
@Validated
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping("/announcements")
    public ApiResponse<PageResponse<AnnouncementResponse>> list(@RequestParam(defaultValue = "0") int page,
                                                                @RequestParam(defaultValue = "10") int size) {
        IPage<Announcement> data = announcementService.list(page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, AnnouncementResponse::from));
    }

    @GetMapping("/announcements/{id}")
    public ApiResponse<AnnouncementResponse> detail(@PathVariable Long id) {
        Announcement announcement = announcementService.getAndIncreaseViews(id);
        return ApiResponse.success(AnnouncementResponse.from(announcement));
    }

    @PostMapping("/admin/announcements")
    public ApiResponse<AnnouncementResponse> create(@AuthenticationPrincipal User user,
                                                    @Valid @RequestBody AnnouncementRequest request) {
        Announcement announcement = new Announcement();
        announcement.setTitle(request.getTitle());
        announcement.setContent(request.getContent());
        announcement.setPinned(Boolean.TRUE.equals(request.getPinned()));
        Announcement saved = announcementService.create(announcement, user);
        return ApiResponse.success(AnnouncementResponse.from(saved));
    }

    @PutMapping("/admin/announcements/{id}")
    public ApiResponse<AnnouncementResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody AnnouncementRequest request) {
        Announcement announcement = new Announcement();
        announcement.setTitle(request.getTitle());
        announcement.setContent(request.getContent());
        announcement.setPinned(Boolean.TRUE.equals(request.getPinned()));
        Announcement saved = announcementService.update(id, announcement);
        return ApiResponse.success(AnnouncementResponse.from(saved));
    }

    @DeleteMapping("/admin/announcements/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        announcementService.delete(id);
        return ApiResponse.success("Deleted", null);
    }
}
