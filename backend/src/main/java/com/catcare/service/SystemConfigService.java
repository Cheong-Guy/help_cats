package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catcare.entity.SystemConfig;
import com.catcare.entity.User;
import com.catcare.mapper.SystemConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SystemConfigService {

    @Autowired
    private SystemConfigMapper systemConfigMapper;

    public List<SystemConfig> listAll() {
        return systemConfigMapper.selectList(
            new LambdaQueryWrapper<SystemConfig>()
                .orderByAsc(SystemConfig::getConfigKey)
        );
    }

    public SystemConfig saveOrUpdate(String configKey, String configValue, String description, User operator) {
        String key = configKey.trim();
        SystemConfig config = systemConfigMapper.selectOne(
            new LambdaQueryWrapper<SystemConfig>()
                .eq(SystemConfig::getConfigKey, key)
                .last("LIMIT 1")
        );

        if (config == null) {
            config = new SystemConfig();
            config.setConfigKey(key);
        }
        config.setConfigValue(configValue);
        config.setDescription(description);
        config.setUpdatedBy(operator.getId());

        if (config.getId() == null) {
            systemConfigMapper.insert(config);
        } else {
            systemConfigMapper.updateById(config);
        }
        return config;
    }

    public void deleteByKey(String configKey) {
        systemConfigMapper.delete(
            new LambdaQueryWrapper<SystemConfig>()
                .eq(SystemConfig::getConfigKey, configKey.trim())
        );
    }
}

