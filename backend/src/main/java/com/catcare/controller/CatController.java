package com.catcare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.catcare.dto.ApiResponse;
import com.catcare.dto.CatReportRequest;
import com.catcare.dto.CatResponse;
import com.catcare.dto.PageResponse;
import com.catcare.entity.Cat;
import com.catcare.entity.CatReport;
import com.catcare.entity.User;
import com.catcare.service.CatService;
import com.catcare.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/cats")
@Validated
public class CatController {

    @Autowired
    private CatService catService;

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping
    public ApiResponse<PageResponse<CatResponse>> list(@RequestParam(required = false) Cat.CatStatus status,
                                                       @RequestParam(required = false) String location,
                                                       @RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "10") int size) {
        IPage<Cat> data = catService.listApprovedCats(status, location, page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, CatResponse::from));
    }

    @GetMapping("/{id}")
    public ApiResponse<CatResponse> detail(@PathVariable Long id) {
        Cat cat = catService.getApprovedCatById(id);
        return ApiResponse.success(CatResponse.from(cat));
    }

    @PostMapping("/report")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER','TEACHER_STUDENT')")
    public ApiResponse<CatResponse> report(@AuthenticationPrincipal User user,
                                           @Valid @RequestBody CatReportRequest request) {
        Cat cat = new Cat();
        cat.setName(request.getName());
        cat.setGender(request.getGender());
        cat.setAge(request.getAge());
        cat.setColor(request.getColor());
        cat.setBreed(request.getBreed());
        cat.setDescription(request.getDescription());
        cat.setLocation(request.getLocation());
        cat.setLatitude(request.getLatitude());
        cat.setLongitude(request.getLongitude());
        cat.setNeutered(Boolean.TRUE.equals(request.getNeutered()));
        cat.setHealthy(Boolean.TRUE.equals(request.getHealthy()));
        cat.setFriendly(Boolean.TRUE.equals(request.getFriendly()));
        cat.setPhotoUrl(request.getPhotoUrl());

        CatReport report = new CatReport();
        report.setStatus(CatReport.ReportStatus.PENDING);
        Cat saved = catService.reportCat(cat, report, user);
        return ApiResponse.success(CatResponse.from(saved));
    }

    @PostMapping("/{id}/photos")
    @PreAuthorize("hasAnyRole('ADMIN','VOLUNTEER')")
    public ApiResponse<List<String>> uploadPhotos(@PathVariable Long id,
                                                  @RequestParam("files") List<MultipartFile> files) {
        List<String> urls = files.stream()
            .map(fileStorageService::storeFile)
            .collect(Collectors.toList());
        catService.addPhotos(id, urls);
        return ApiResponse.success(urls);
    }
}
