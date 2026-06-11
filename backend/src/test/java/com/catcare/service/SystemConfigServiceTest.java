package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catcare.entity.SystemConfig;
import com.catcare.entity.User;
import com.catcare.mapper.SystemConfigMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SystemConfigServiceTest {

    @Mock
    private SystemConfigMapper systemConfigMapper;

    @InjectMocks
    private SystemConfigService systemConfigService;

    @Test
    void saveOrUpdateShouldInsertWhenKeyNotExists() {
        User user = new User();
        user.setId(8L);

        when(systemConfigMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        SystemConfig result = systemConfigService.saveOrUpdate(
            "system.name",
            "Cat Care",
            "name",
            user
        );

        assertEquals("system.name", result.getConfigKey());
        assertEquals("Cat Care", result.getConfigValue());
        assertEquals(user.getId(), result.getUpdatedBy());
        verify(systemConfigMapper).insert(result);
    }

    @Test
    void saveOrUpdateShouldUpdateWhenExists() {
        User user = new User();
        user.setId(8L);

        SystemConfig existing = new SystemConfig();
        existing.setId(99L);
        existing.setConfigKey("dashboard.refreshSeconds");
        existing.setConfigValue("60");

        when(systemConfigMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existing);

        SystemConfig result = systemConfigService.saveOrUpdate(
            "dashboard.refreshSeconds",
            "30",
            "refresh",
            user
        );

        assertEquals("30", result.getConfigValue());
        assertEquals("refresh", result.getDescription());
        assertEquals(user.getId(), result.getUpdatedBy());
        verify(systemConfigMapper).updateById(existing);
    }
}
