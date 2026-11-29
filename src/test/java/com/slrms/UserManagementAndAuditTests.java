package com.slrms;

import com.slrms.dto.PasswordChangeDTO;
import com.slrms.dto.ProfileUpdateDTO;
import com.slrms.dto.UserCreateDTO;
import com.slrms.dto.UserEditDTO;
import com.slrms.entity.AuditLog;
import com.slrms.entity.Role;
import com.slrms.entity.User;
import com.slrms.repository.AuditLogRepository;
import com.slrms.repository.RoleRepository;
import com.slrms.repository.UserRepository;
import com.slrms.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class UserManagementAndAuditTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User adminUser;
    private User officerUser;
    private Role officerRole;

    @BeforeEach
    void setUp() {
        Role superAdminRole = roleRepository.findByName("ROLE_SUPER_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_SUPER_ADMIN", "Super Admin")));
        officerRole = roleRepository.findByName("ROLE_LAND_OFFICER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_LAND_OFFICER", "Officer")));

        adminUser = userRepository.findByUsername("admin")
                .orElseGet(() -> userRepository.save(User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("Admin@12345"))
                        .fullName("System Administrator")
                        .email("admin@slrms.gov")
                        .roles(new HashSet<>(Set.of(superAdminRole)))
                        .enabled(true)
                        .accountNonLocked(true)
                        .build()));

        officerUser = userRepository.findByUsername("officer_phase9")
                .orElseGet(() -> userRepository.save(User.builder()
                        .username("officer_phase9")
                        .password(passwordEncoder.encode("Password@123"))
                        .fullName("Officer Phase 9")
                        .email("officer_p9@slrms.gov")
                        .roles(new HashSet<>(Set.of(officerRole)))
                        .enabled(true)
                        .accountNonLocked(true)
                        .build()));
    }

    @Test
    @DisplayName("Super Admin can view user management page")
    @WithMockUser(username = "admin", roles = {"SUPER_ADMIN"})
    void testUserListAccessBySuperAdmin() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/users/list"))
                .andExpect(model().attributeExists("users"))
                .andExpect(model().attribute("activeMenu", "users"));
    }

    @Test
    @DisplayName("Land Officer is forbidden from viewing user management")
    @WithMockUser(username = "officer_phase9", roles = {"LAND_OFFICER"})
    void testUserListForbiddenForLandOfficer() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Super Admin can create a new Land Officer user with audit logging")
    @WithMockUser(username = "admin", roles = {"SUPER_ADMIN"})
    void testCreateUserSuccess() throws Exception {
        mockMvc.perform(post("/admin/users/create")
                        .with(csrf())
                        .param("username", "new_officer_10")
                        .param("password", "SecurePass@123")
                        .param("fullName", "New Officer Ten")
                        .param("email", "newofficer10@slrms.gov")
                        .param("phoneNumber", "9876543210")
                        .param("role", "ROLE_LAND_OFFICER")
                        .param("enabled", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("successMessage"));

        User created = userRepository.findByUsername("new_officer_10").orElse(null);
        assertNotNull(created);
        assertEquals("New Officer Ten", created.getFullName());
        assertTrue(created.hasRole("ROLE_LAND_OFFICER"));
        assertTrue(passwordEncoder.matches("SecurePass@123", created.getPassword()));

        // Verify audit log entry exists
        List<AuditLog> logs = auditLogRepository.findTop10ByOrderByCreatedAtDesc();
        boolean foundAudit = logs.stream().anyMatch(l -> "USER_CREATED".equals(l.getAction()) && l.getDescription().contains("new_officer_10"));
        assertTrue(foundAudit);
    }

    @Test
    @DisplayName("Super Admin can edit an existing user's full name and email")
    @WithMockUser(username = "admin", roles = {"SUPER_ADMIN"})
    void testEditUserSuccess() throws Exception {
        mockMvc.perform(post("/admin/users/edit/" + officerUser.getId())
                        .with(csrf())
                        .param("id", officerUser.getId().toString())
                        .param("username", officerUser.getUsername())
                        .param("fullName", "Officer Updated Name")
                        .param("email", "officer_updated@slrms.gov")
                        .param("phoneNumber", "9123456789")
                        .param("role", "ROLE_LAND_OFFICER")
                        .param("enabled", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("successMessage"));

        User updated = userRepository.findById(officerUser.getId()).orElse(null);
        assertNotNull(updated);
        assertEquals("Officer Updated Name", updated.getFullName());
        assertEquals("officer_updated@slrms.gov", updated.getEmail());
    }

    @Test
    @DisplayName("Super Admin can toggle user status between active and inactive")
    @WithMockUser(username = "admin", roles = {"SUPER_ADMIN"})
    void testToggleUserStatus() throws Exception {
        assertTrue(officerUser.isEnabled());

        mockMvc.perform(post("/admin/users/toggle-status/" + officerUser.getId())
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        User toggled = userRepository.findById(officerUser.getId()).orElse(null);
        assertNotNull(toggled);
        assertFalse(toggled.isEnabled());
    }

    @Test
    @DisplayName("Primary admin account cannot be deactivated")
    @WithMockUser(username = "admin", roles = {"SUPER_ADMIN"})
    void testCannotDeactivatePrimaryAdmin() throws Exception {
        mockMvc.perform(post("/admin/users/toggle-status/" + adminUser.getId())
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("errorMessage"));

        User adminAfter = userRepository.findByUsername("admin").orElse(null);
        assertNotNull(adminAfter);
        assertTrue(adminAfter.isEnabled());
    }

    @Test
    @DisplayName("Admin can reset another user's password")
    @WithMockUser(username = "admin", roles = {"SUPER_ADMIN"})
    void testResetPasswordSuccess() throws Exception {
        mockMvc.perform(post("/admin/users/reset-password/" + officerUser.getId())
                        .with(csrf())
                        .param("newPassword", "NewHashedPass@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("successMessage"));

        User userAfter = userRepository.findById(officerUser.getId()).orElse(null);
        assertNotNull(userAfter);
        assertTrue(passwordEncoder.matches("NewHashedPass@123", userAfter.getPassword()));
    }

    @Test
    @DisplayName("Super Admin can view audit logs with cryptographic hash")
    @WithMockUser(username = "admin", roles = {"SUPER_ADMIN"})
    void testAuditLogViewerAccessBySuperAdmin() throws Exception {
        mockMvc.perform(get("/admin/audit-logs"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/audit/list"))
                .andExpect(model().attributeExists("logs"))
                .andExpect(model().attributeExists("actions"))
                .andExpect(model().attribute("activeMenu", "audit"));
    }

    @Test
    @DisplayName("Officer is forbidden from viewing audit logs")
    @WithMockUser(username = "officer_phase9", roles = {"LAND_OFFICER"})
    void testAuditLogViewerForbiddenForOfficer() throws Exception {
        mockMvc.perform(get("/admin/audit-logs"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("User can view and update personal profile and change password")
    @WithMockUser(username = "officer_phase9", roles = {"LAND_OFFICER"})
    void testProfileViewAndChangePassword() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view"))
                .andExpect(model().attributeExists("user"))
                .andExpect(model().attributeExists("profileDTO"))
                .andExpect(model().attributeExists("passwordDTO"));

        // Change password
        mockMvc.perform(post("/profile/change-password")
                        .with(csrf())
                        .param("currentPassword", "Password@123")
                        .param("newPassword", "BrandNewPass@999")
                        .param("confirmPassword", "BrandNewPass@999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"))
                .andExpect(flash().attributeExists("successMessage"));

        User userAfter = userRepository.findById(officerUser.getId()).orElse(null);
        assertNotNull(userAfter);
        assertTrue(passwordEncoder.matches("BrandNewPass@999", userAfter.getPassword()));
    }
}
