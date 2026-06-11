package com.catcare.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catcare.entity.SystemConfig;
import com.catcare.entity.User;
import com.catcare.mapper.SystemConfigMapper;
import com.catcare.mapper.UserMapper;
import com.catcare.service.UserRoleBindingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class AppInit {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    @Order(0)
    public CommandLineRunner bootstrapSchema(DataSource dataSource,
                                             ResourceLoader resourceLoader) {
        return args -> {
            if (tableExists(dataSource, "users")) {
                return;
            }

            ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
            populator.setSqlScriptEncoding("UTF-8");
            populator.addScript(resourceLoader.getResource("classpath:db_schema.sql"));
            populator.execute(dataSource);
        };
    }

    @Bean
    @Order(1)
    public CommandLineRunner initAdmin(UserMapper userMapper,
                                       SystemConfigMapper systemConfigMapper,
                                       UserRoleBindingService userRoleBindingService,
                                       @Value("${file.upload-path}") String uploadPath) {
        return args -> {
            User admin = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, "admin")
                    .last("LIMIT 1")
            );
            if (admin == null) {
                admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setName("System Admin");
                admin.setRole(User.Role.ADMIN);
                admin.setEnabled(true);
                userMapper.insert(admin);
            } else if (admin.getRole() == null) {
                admin.setRole(User.Role.ADMIN);
                userMapper.updateById(admin);
            }
            userRoleBindingService.bindSingleRole(admin.getId(), admin.getRole());

            initSystemConfig(systemConfigMapper, "system.name", "校园流浪猫云养护系统", "系统名称");
            initSystemConfig(systemConfigMapper, "adoption.autoCloseOnApprove", "true", "领养审核通过后自动关闭帖子");
            initSystemConfig(systemConfigMapper, "dashboard.refreshSeconds", "60", "看板推荐刷新秒数");

            Path path = Paths.get(uploadPath).toAbsolutePath().normalize();
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        };
    }

    private void initSystemConfig(SystemConfigMapper systemConfigMapper,
                                  String key,
                                  String value,
                                  String description) {
        Long count = systemConfigMapper.selectCount(
            new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, key)
        );
        if (count != null && count > 0) {
            return;
        }
        SystemConfig config = new SystemConfig();
        config.setConfigKey(key);
        config.setConfigValue(value);
        config.setDescription(description);
        systemConfigMapper.insert(config);
    }

    private boolean tableExists(DataSource dataSource, String tableName) throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            String catalog = connection.getCatalog();
            try (ResultSet resultSet = metaData.getTables(catalog, null, tableName, new String[]{"TABLE"})) {
                return resultSet.next();
            }
        }
    }
}
