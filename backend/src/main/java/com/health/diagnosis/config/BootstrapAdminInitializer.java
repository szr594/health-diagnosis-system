package com.health.diagnosis.config;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.health.diagnosis.entity.User;
import com.health.diagnosis.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/** Creates an initial administrator only when explicitly configured. */
@Slf4j
@Component
@RequiredArgsConstructor
public class BootstrapAdminInitializer implements ApplicationRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${health.bootstrap.admin-username:}")
    private String username;

    @Value("${health.bootstrap.admin-password:}")
    private String password;

    @Override
    public void run(ApplicationArguments args) {
        boolean hasUsername = StringUtils.hasText(username);
        boolean hasPassword = StringUtils.hasText(password);
        if (!hasUsername && !hasPassword) {
            log.info("未配置初始管理员，跳过自动创建");
            return;
        }
        if (!hasUsername || !hasPassword) {
            throw new IllegalStateException("BOOTSTRAP_ADMIN_USERNAME and BOOTSTRAP_ADMIN_PASSWORD must be set together");
        }
        if (password.length() < 12 || password.toLowerCase().contains("change_me")) {
            throw new IllegalStateException("BOOTSTRAP_ADMIN_PASSWORD must contain at least 12 non-placeholder characters");
        }

        Long existing = userMapper.selectCount(
                Wrappers.<User>lambdaQuery().eq(User::getUsername, username.trim()));
        if (existing != null && existing > 0) {
            log.info("初始管理员账号已存在，跳过自动创建: username={}", username.trim());
            return;
        }

        User admin = new User();
        admin.setUsername(username.trim());
        admin.setNickname("系统管理员");
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(2);
        admin.setStatus(1);
        admin.setGender(0);
        userMapper.insert(admin);
        log.warn("已从环境变量创建初始管理员，请在首次登录后轮换密码: username={}", username.trim());
    }
}
