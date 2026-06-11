package com.catcare.dto;

import com.catcare.entity.User;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserResponse {

    private Long id;
    private String username;
    private String studentId;
    private String name;
    private String department;
    private String phone;
    private String email;
    private String avatar;
    private Boolean willingToHelp;
    private User.Role role;
    private Boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static UserResponse from(User user) {
        UserResponse resp = new UserResponse();
        resp.setId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setStudentId(user.getStudentId());
        resp.setName(user.getName());
        resp.setDepartment(user.getDepartment());
        resp.setPhone(user.getPhone());
        resp.setEmail(user.getEmail());
        resp.setAvatar(user.getAvatar());
        resp.setWillingToHelp(user.getWillingToHelp());
        resp.setRole(user.getRole());
        resp.setEnabled(user.isEnabled());
        resp.setCreatedAt(user.getCreatedAt());
        resp.setUpdatedAt(user.getUpdatedAt());
        return resp;
    }
}
