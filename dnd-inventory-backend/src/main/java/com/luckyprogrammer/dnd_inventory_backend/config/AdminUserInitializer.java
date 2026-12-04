package com.luckyprogrammer.dnd_inventory_backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.luckyprogrammer.dnd_inventory_backend.entities.User;
import com.luckyprogrammer.dnd_inventory_backend.enums.Role;
import com.luckyprogrammer.dnd_inventory_backend.repositories.UserRepository;

@Component
public class AdminUserInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminUserInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;

    public AdminUserInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.admin.username}") String adminUsername,
            @Value("${app.security.admin.password}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.countByRoleAndEnableTrue(Role.ADMIN) > 0) {
            return;
        }

        String normalizedUsername = adminUsername.trim();
        if (userRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
            log.warn("No se creó el ADMIN inicial porque el usuario '{}' ya existe.", normalizedUsername);
            return;
        }

        User admin = new User();
        admin.setUsername(normalizedUsername);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole(Role.ADMIN);
        admin.setEnable(true);

        userRepository.save(admin);
        log.info("Usuario ADMIN inicial '{}' creado correctamente.", normalizedUsername);
    }
}