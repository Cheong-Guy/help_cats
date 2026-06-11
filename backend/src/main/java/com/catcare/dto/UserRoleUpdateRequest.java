package com.catcare.dto;

import com.catcare.entity.User;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class UserRoleUpdateRequest {

    @NotNull
    private User.Role role;
}
