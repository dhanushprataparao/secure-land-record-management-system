package com.slrms.config;

import com.slrms.entity.Role;
import com.slrms.entity.User;
import com.slrms.repository.RoleRepository;
import com.slrms.repository.UserRepository;
import com.slrms.service.AuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.email:admin@slrms.local}")
    private String adminEmail;

    @Value("${app.admin.password:Admin@12345}")
    private String adminPassword;

    @Value("${app.admin.fullname:System Administrator}")
    private String adminFullName;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           AuditService auditService) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Ensure core roles exist
        Role superAdminRole = findOrCreateRole("ROLE_SUPER_ADMIN", "Full system administration and oversight");
        findOrCreateRole("ROLE_LAND_OFFICER", "Land record registration, search, and update");
        findOrCreateRole("ROLE_APPROVING_OFFICER", "Review and approve/reject ownership transfer requests");
        findOrCreateRole("ROLE_PUBLIC_USER", "Public land record search access");

        // Ensure at least one Super Admin exists with valid BCrypt password
        User admin = userRepository.findByUsername(adminUsername).orElse(null);
        if (admin == null) {
            log.info("Creating initial administrator account: {}", adminUsername);
            admin = User.builder()
                    .username(adminUsername)
                    .password(passwordEncoder.encode(adminPassword))
                    .fullName(adminFullName)
                    .email(adminEmail)
                    .phoneNumber("0000000000")
                    .enabled(true)
                    .accountNonLocked(true)
                    .roles(Set.of(superAdminRole))
                    .build();
            admin = userRepository.saveAndFlush(admin);
            auditService.log(admin, "USER_CREATED", "USER", admin.getId().toString(),
                    "Initial Super Admin account initialized automatically on system startup");
            log.info("Initial administrator account created successfully.");
        } else {
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setEnabled(true);
            admin.setAccountNonLocked(true);
            admin.setFailedLoginAttempts(0);
            admin.setLockTime(null);
            userRepository.save(admin);
        }

        // Ensure demo users have properly hashed passwords
        for (String demoUser : new String[]{"officer1", "approver1", "citizen1"}) {
            userRepository.findByUsername(demoUser).ifPresent(u -> {
                u.setPassword(passwordEncoder.encode("Password@123"));
                u.setAccountNonLocked(true);
                u.setFailedLoginAttempts(0);
                userRepository.save(u);
            });
        }
    }

    private Role findOrCreateRole(String roleName, String description) {
        return roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(new Role(roleName, description)));
    }
}
