package com.nexashop.backend.config;

import com.nexashop.backend.entity.Admin;
import com.nexashop.backend.repository.AdminRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    @org.springframework.beans.factory.annotation.Value("${app.admin.email:admin@nexashop.com}")
    private String adminEmail;

    @org.springframework.beans.factory.annotation.Value("${app.admin.password:}")
    private String adminPassword;

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            Admin admin = adminRepository.findByEmail(adminEmail).orElse(null);
            
            if (admin == null && !adminPassword.isBlank()) {
                admin = new Admin();
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode(adminPassword));
                adminRepository.save(admin);
                logger.info("Default admin user created successfully");
            } else {
                logger.debug("Admin user already exists in database");
            }
        };
    }
}
