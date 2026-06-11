package com.catcare.controller;

import com.catcare.dto.ApiResponse;
import com.catcare.dto.UpdatePasswordRequest;
import com.catcare.dto.UpdateProfileRequest;
import com.catcare.dto.UserResponse;
import com.catcare.entity.User;
import com.catcare.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/users")
@Validated
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/me")
    public ApiResponse<UserResponse> me(@AuthenticationPrincipal User user) {
        return ApiResponse.success(UserResponse.from(user));
    }

    @PutMapping("/me")
    public ApiResponse<UserResponse> updateProfile(@AuthenticationPrincipal User user,
                                                   @Valid @RequestBody UpdateProfileRequest request) {
        User updated = new User();
        updated.setName(request.getName());
        updated.setDepartment(request.getDepartment());
        updated.setPhone(request.getPhone());
        updated.setEmail(request.getEmail());
        updated.setAvatar(request.getAvatar());
        updated.setWillingToHelp(Boolean.TRUE.equals(request.getWillingToHelp()));
        User saved = userService.updateUserProfile(user.getId(), updated);
        return ApiResponse.success(UserResponse.from(saved));
    }

    @PutMapping("/me/password")
    public ApiResponse<UserResponse> updatePassword(@AuthenticationPrincipal User user,
                                                    @Valid @RequestBody UpdatePasswordRequest request) {
        User saved = userService.updatePassword(user.getId(), request.getOldPassword(), request.getNewPassword());
        return ApiResponse.success(UserResponse.from(saved));
    }
}
