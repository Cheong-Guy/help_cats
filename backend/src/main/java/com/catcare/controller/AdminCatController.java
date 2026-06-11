package com.catcare.controller;

import com.catcare.dto.ApiResponse;
import com.catcare.dto.CatResponse;
import com.catcare.dto.CatUpdateRequest;
import com.catcare.entity.Cat;
import com.catcare.service.CatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/admin/cats")
@Validated
public class AdminCatController {

    @Autowired
    private CatService catService;

    @PutMapping("/{id}")
    public ApiResponse<CatResponse> update(@PathVariable Long id,
                                           @Valid @RequestBody CatUpdateRequest request) {
        Cat cat = new Cat();
        cat.setName(request.getName());
        cat.setStatus(request.getStatus());
        cat.setGender(request.getGender());
        cat.setAge(request.getAge());
        cat.setColor(request.getColor());
        cat.setBreed(request.getBreed());
        cat.setDescription(request.getDescription());
        cat.setLocation(request.getLocation());
        cat.setLatitude(request.getLatitude());
        cat.setLongitude(request.getLongitude());
        cat.setNeutered(request.getNeutered());
        cat.setHealthy(request.getHealthy());
        cat.setFriendly(request.getFriendly());
        cat.setPhotoUrl(request.getPhotoUrl());

        Cat saved = catService.updateCat(id, cat);
        return ApiResponse.success(CatResponse.from(saved));
    }
}
