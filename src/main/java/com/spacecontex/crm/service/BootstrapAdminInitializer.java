package com.spacecontext.crm.service;

import com.spacecontext.crm.model.CrmUser;
import com.spacecontext.crm.repository.CrmUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BootstrapAdminInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(BootstrapAdminInitializer.class);

    private final CrmUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${CRM_ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${CRM_ADMIN_PASSWORD:}")
    private String adminPassword;

    public BootstrapAdminInitializer(CrmUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (adminEmail.isBlank() && adminPassword.isBlank()) {
            logger.warn("CRM_ADMIN_EMAIL and CRM_ADMIN_PASSWORD are not set; no bootstrap admin was created");
            return;
        }
        if (adminEmail.isBlank() || adminPassword.length() < 12) {
            throw new IllegalStateException("Set CRM_ADMIN_EMAIL and a CRM_ADMIN_PASSWORD of at least 12 characters");
        }

        String normalizedEmail = adminEmail.trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) return;

        CrmUser admin = new CrmUser();
        admin.setEmail(normalizedEmail);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRole("ADMIN");
        userRepository.save(admin);
    }
}