package com.catcare.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catcare.entity.SysRole;
import com.catcare.entity.SysUserRole;
import com.catcare.entity.User;
import com.catcare.mapper.SysRoleMapper;
import com.catcare.mapper.SysUserRoleMapper;
import com.catcare.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.selectOne(
            new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .last("LIMIT 1")
        );
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }

        SysUserRole relation = sysUserRoleMapper.selectOne(
            new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, user.getId())
                .last("LIMIT 1")
        );
        if (relation != null) {
            SysRole sysRole = sysRoleMapper.selectById(relation.getRoleId());
            if (sysRole != null && sysRole.getCode() != null) {
                try {
                    user.setRole(User.Role.valueOf(sysRole.getCode()));
                } catch (IllegalArgumentException ignored) {
                    // Keep fallback role from users.role
                }
            }
        }
        return user;
    }
}
