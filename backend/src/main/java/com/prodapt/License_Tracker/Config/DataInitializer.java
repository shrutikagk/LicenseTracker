package com.prodapt.License_Tracker.Config;

import com.prodapt.License_Tracker.Entity.Role;
import com.prodapt.License_Tracker.Entity.User;
import com.prodapt.License_Tracker.Repository.UserRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod") // Only run this initializer in non-production environments
public class DataInitializer implements CommandLineRunner {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        
        
    }

    @Override
    public void run(String... args) throws Exception {
        // Create a default admin if none exists
        if (userRepo.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            userRepo.save(admin);
            System.out.println("[DataInitializer] Created default admin user: admin / admin123");
            return;
        }

        // If an admin exists but password doesn't look like BCrypt, reset to a safe default (dev only)
        userRepo.findByUsername("admin").ifPresent(admin -> {
            String stored = admin.getPassword();
            if (stored == null || !stored.startsWith("$2")) {
                admin.setPassword(passwordEncoder.encode("admin123"));
                userRepo.save(admin);
                System.out.println("[DataInitializer] Replaced non-BCrypt admin password with default (admin123). Change it immediately in production or via secure flow.");
            }
        });
    }
}