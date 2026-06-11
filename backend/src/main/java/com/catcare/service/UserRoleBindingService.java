package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catcare.entity.SysRole;
import com.catcare.entity.SysUserRole;
import com.catcare.entity.User;
import com.catcare.mapper.SysRoleMapper;
import com.catcare.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserRoleBindingService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    public void bindSingleRole(Long userId, User.Role role) {
        if (userId == null || role == null) {
            return;
        }

        SysRole sysRole = sysRoleMapper.selectOne(
            new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getCode, role.name())
                .last("LIMIT 1")
        );
        if (sysRole == null) {
            return;
        }

        sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));

        SysUserRole relation = new SysUserRole();
        relation.setUserId(userId);
        relation.setRoleId(sysRole.getId());
        sysUserRoleMapper.insert(relation);
    }
}

