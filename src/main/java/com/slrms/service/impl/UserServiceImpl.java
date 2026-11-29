package com.slrms.service.impl;

import com.slrms.dto.PasswordChangeDTO;
import com.slrms.dto.ProfileUpdateDTO;
import com.slrms.dto.PublicRegisterDTO;
import com.slrms.dto.UserCreateDTO;
import com.slrms.dto.UserEditDTO;
import com.slrms.entity.Role;
import com.slrms.entity.User;
import com.slrms.repository.RoleRepository;
import com.slrms.repository.UserRepository;
import com.slrms.service.AuditService;
import com.slrms.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder,
                           AuditService auditService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> searchUsers(String keyword, Pageable pageable) {
        return userRepository.searchUsers(keyword, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found with username: " + username));
    }

    @Override
    public User createUser(UserCreateDTO dto, User adminUser) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username '" + dto.getUsername() + "' is already taken.");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email address '" + dto.getEmail() + "' is already registered.");
        }

        Role role = roleRepository.findByName(dto.getRole())
                .orElseThrow(() -> new IllegalArgumentException("Invalid role selected: " + dto.getRole()));

        User user = User.builder()
                .username(dto.getUsername().trim().toLowerCase())
                .password(passwordEncoder.encode(dto.getPassword()))
                .fullName(dto.getFullName().trim())
                .email(dto.getEmail().trim().toLowerCase())
                .phoneNumber(dto.getPhoneNumber() != null ? dto.getPhoneNumber().trim() : null)
                .roles(new HashSet<>(Set.of(role)))
                .enabled(dto.isEnabled())
                .accountNonLocked(true)
                .build();

        User saved = userRepository.save(user);

        auditService.log(adminUser, "USER_CREATED", "USER", saved.getId().toString(),
                "Created user account '" + saved.getUsername() + "' with role " + role.getName());

        return saved;
    }

    @Override
    public User registerPublicUser(PublicRegisterDTO dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match. Please verify your confirmation password.");
        }
        if (userRepository.existsByUsername(dto.getUsername().trim().toLowerCase())) {
            throw new IllegalArgumentException("Username '" + dto.getUsername() + "' is already taken.");
        }
        if (userRepository.existsByEmail(dto.getEmail().trim().toLowerCase())) {
            throw new IllegalArgumentException("Email address '" + dto.getEmail() + "' is already registered.");
        }

        Role publicRole = roleRepository.findByName("ROLE_PUBLIC_USER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_PUBLIC_USER", "Public land search access")));

        User user = User.builder()
                .username(dto.getUsername().trim().toLowerCase())
                .password(passwordEncoder.encode(dto.getPassword()))
                .fullName(dto.getFullName().trim())
                .email(dto.getEmail().trim().toLowerCase())
                .phoneNumber(dto.getPhoneNumber() != null ? dto.getPhoneNumber().trim() : null)
                .roles(new HashSet<>(Set.of(publicRole)))
                .enabled(true)
                .accountNonLocked(true)
                .build();

        User saved = userRepository.save(user);

        auditService.log(saved, "PUBLIC_USER_REGISTERED", "USER", saved.getId().toString(),
                "Citizen registered new public account '" + saved.getUsername() + "'");

        return saved;
    }

    @Override
    public User updateUser(Long id, UserEditDTO dto, User adminUser) {
        User user = findById(id);

        // Protect primary admin from demotion
        if ("admin".equalsIgnoreCase(user.getUsername()) && !"ROLE_SUPER_ADMIN".equals(dto.getRole())) {
            throw new IllegalStateException("Primary system administrator role cannot be altered.");
        }

        // Email uniqueness check (excluding self)
        userRepository.findByEmail(dto.getEmail().trim().toLowerCase()).ifPresent(existing -> {
            if (!existing.getId().equals(user.getId())) {
                throw new IllegalArgumentException("Email address is already in use by another user.");
            }
        });

        String prevDetails = "name=" + user.getFullName() + ", email=" + user.getEmail() + ", role=" + user.getPrimaryRoleName() + ", enabled=" + user.isEnabled();

        user.setFullName(dto.getFullName().trim());
        user.setEmail(dto.getEmail().trim().toLowerCase());
        user.setPhoneNumber(dto.getPhoneNumber() != null ? dto.getPhoneNumber().trim() : null);

        // Protect primary admin from disabling
        if ("admin".equalsIgnoreCase(user.getUsername())) {
            user.setEnabled(true);
        } else {
            user.setEnabled(dto.isEnabled());
        }

        Role role = roleRepository.findByName(dto.getRole())
                .orElseThrow(() -> new IllegalArgumentException("Invalid role selected: " + dto.getRole()));
        user.setRoles(new HashSet<>(Set.of(role)));

        User updated = userRepository.save(user);

        String newDetails = "name=" + updated.getFullName() + ", email=" + updated.getEmail() + ", role=" + updated.getPrimaryRoleName() + ", enabled=" + updated.isEnabled();
        auditService.log(adminUser, "USER_UPDATED", "USER", updated.getId().toString(),
                "Updated user account '" + updated.getUsername() + "'", prevDetails, newDetails, null);

        return updated;
    }

    @Override
    public void toggleUserStatus(Long id, User adminUser) {
        User user = findById(id);

        if ("admin".equalsIgnoreCase(user.getUsername())) {
            throw new IllegalStateException("The primary system administrator account cannot be deactivated.");
        }
        if (adminUser != null && adminUser.getId().equals(user.getId())) {
            throw new IllegalStateException("You cannot deactivate your own active session account.");
        }

        boolean newStatus = !user.isEnabled();
        user.setEnabled(newStatus);
        if (newStatus) {
            user.setAccountNonLocked(true);
            user.setFailedLoginAttempts(0);
            user.setLockTime(null);
        }

        userRepository.save(user);

        String action = newStatus ? "USER_ACTIVATED" : "USER_DEACTIVATED";
        auditService.log(adminUser, action, "USER", user.getId().toString(),
                (newStatus ? "Activated" : "Deactivated") + " user account '" + user.getUsername() + "'");
    }

    @Override
    public void resetPassword(Long id, String newPassword, User adminUser) {
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters long.");
        }

        User user = findById(id);
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setAccountNonLocked(true);
        user.setFailedLoginAttempts(0);
        user.setLockTime(null);

        userRepository.save(user);

        auditService.log(adminUser, "PASSWORD_RESET_BY_ADMIN", "USER", user.getId().toString(),
                "Administrator reset password for user account '" + user.getUsername() + "'");
    }

    @Override
    public void updateProfile(User user, ProfileUpdateDTO dto) {
        User managedUser = findById(user.getId());
        managedUser.setFullName(dto.getFullName().trim());
        managedUser.setPhoneNumber(dto.getPhoneNumber() != null ? dto.getPhoneNumber().trim() : null);

        userRepository.save(managedUser);

        auditService.log(managedUser, "PROFILE_UPDATED", "USER", managedUser.getId().toString(),
                "User updated personal profile details");
    }

    @Override
    public void changePassword(User user, PasswordChangeDTO dto) {
        User managedUser = findById(user.getId());

        if (!passwordEncoder.matches(dto.getCurrentPassword(), managedUser.getPassword())) {
            throw new IllegalArgumentException("Current password does not match our records.");
        }
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirmation password do not match.");
        }
        if (passwordEncoder.matches(dto.getNewPassword(), managedUser.getPassword())) {
            throw new IllegalArgumentException("New password cannot be identical to your current password.");
        }

        managedUser.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(managedUser);

        auditService.log(managedUser, "PASSWORD_CHANGED", "USER", managedUser.getId().toString(),
                "User successfully changed account password");
    }
}
