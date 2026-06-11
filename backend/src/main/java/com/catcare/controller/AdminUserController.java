package com.catcare.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.catcare.dto.ApiResponse;
import com.catcare.dto.PageResponse;
import com.catcare.dto.UserRoleUpdateRequest;
import com.catcare.dto.UserResponse;
import com.catcare.entity.User;
import com.catcare.service.OperationLogService;
import com.catcare.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/admin/users")
@Validated
public class AdminUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping
    public ApiResponse<PageResponse<UserResponse>> list(@RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "10") int size) {
        IPage<User> data = userService.listUsers(page, size);
        return ApiResponse.success(PageResponse.fromIPage(data, UserResponse::from));
    }

    @PutMapping("/{id}/disable")
    public ApiResponse<Void> disable(@PathVariable Long id,
                                     @AuthenticationPrincipal User user,
                                     HttpServletRequest httpRequest) {
        userService.disableUser(id);
        operationLogService.log(
            user.getId(),
            "SYSTEM",
            "DISABLE_USER",
            "targetUserId=" + id,
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success("User disabled", null);
    }

    @PutMapping("/{id}/enable")
    public ApiResponse<Void> enable(@PathVariable Long id,
                                    @AuthenticationPrincipal User user,
                                    HttpServletRequest httpRequest) {
        userService.enableUser(id);
        operationLogService.log(
            user.getId(),
            "SYSTEM",
            "ENABLE_USER",
            "targetUserId=" + id,
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success("User enabled", null);
    }

    @PutMapping("/{id}/role")
    public ApiResponse<UserResponse> updateRole(@PathVariable Long id,
                                                @AuthenticationPrincipal User user,
                                                @Valid @RequestBody UserRoleUpdateRequest request,
                                                HttpServletRequest httpRequest) {
        User updated = userService.updateUserRole(id, request.getRole());
        operationLogService.log(
            user.getId(),
            "SYSTEM",
            "UPDATE_USER_ROLE",
            "targetUserId=" + id + ", role=" + request.getRole(),
            httpRequest.getRemoteAddr()
        );
        return ApiResponse.success(UserResponse.from(updated));
    }
}
