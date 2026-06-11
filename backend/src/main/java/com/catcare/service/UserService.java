package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catcare.entity.User;
import com.catcare.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRoleBindingService userRoleBindingService;

    public User registerUser(User user) {
        if (existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (user.getStudentId() != null && !user.getStudentId().isBlank() && existsByStudentId(user.getStudentId())) {
            throw new RuntimeException("Student id already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(true);
        if (user.getRole() == null) {
            user.setRole(User.Role.TEACHER_STUDENT);
        }
        userMapper.insert(user);
        userRoleBindingService.bindSingleRole(user.getId(), user.getRole());
        return user;
    }

    public User updateUserProfile(Long userId, User userDetails) {
        User user = getUserById(userId);

        user.setName(userDetails.getName());
        user.setDepartment(userDetails.getDepartment());
        user.setPhone(userDetails.getPhone());
        user.setEmail(userDetails.getEmail());
        user.setAvatar(userDetails.getAvatar());
        user.setWillingToHelp(userDetails.getWillingToHelp());

        userMapper.updateById(user);
        return user;
    }

    public User updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = getUserById(userId);

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Old password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        return user;
    }

    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(
            userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username).last("LIMIT 1"))
        );
    }

    public User getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        return user;
    }

    public void disableUser(Long userId) {
        User user = getUserById(userId);
        user.setEnabled(false);
        userMapper.updateById(user);
    }

    public void enableUser(Long userId) {
        User user = getUserById(userId);
        user.setEnabled(true);
        userMapper.updateById(user);
    }

    public User updateUserRole(Long userId, User.Role role) {
        User user = getUserById(userId);
        user.setRole(role);
        userMapper.updateById(user);
        userRoleBindingService.bindSingleRole(user.getId(), user.getRole());
        return user;
    }

    public IPage<User> listUsers(int page, int size) {
        Page<User> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
            .orderByDesc(User::getCreatedAt);
        return userMapper.selectPage(mpPage, wrapper);
    }

    public boolean existsByUsername(String username) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        return count != null && count > 0;
    }

    public boolean existsByStudentId(String studentId) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getStudentId, studentId));
        return count != null && count > 0;
    }
}
