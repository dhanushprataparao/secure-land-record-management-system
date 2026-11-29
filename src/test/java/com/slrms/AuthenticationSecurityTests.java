package com.slrms;

import com.slrms.entity.Role;
import com.slrms.entity.User;
import com.slrms.repository.RoleRepository;
import com.slrms.repository.UserRepository;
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
class AuthenticationSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        Role adminRole = roleRepository.findByName("ROLE_SUPER_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_SUPER_ADMIN", "Admin")));
        Role officerRole = roleRepository.findByName("ROLE_LAND_OFFICER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_LAND_OFFICER", "Officer")));

        if (!userRepository.existsByUsername("test_admin_auth")) {
            User admin = User.builder()
                    .username("test_admin_auth")
                    .password(passwordEncoder.encode("Secret@123"))
                    .fullName("Auth Test Admin")
                    .email("admin_auth@test.com")
                    .enabled(true)
                    .accountNonLocked(true)
                    .roles(Set.of(adminRole))
                    .build();
            userRepository.save(admin);
        }

        if (!userRepository.existsByUsername("test_officer_auth")) {
            User officer = User.builder()
                    .username("test_officer_auth")
                    .password(passwordEncoder.encode("Officer@123"))
                    .fullName("Auth Test Officer")
                    .email("officer_auth@test.com")
                    .enabled(true)
                    .accountNonLocked(true)
                    .roles(Set.of(officerRole))
                    .build();
            userRepository.save(officer);
        }
    }

    @Test
    @DisplayName("LoginPage is accessible anonymously")
    void testLoginPageAccessible() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    @DisplayName("Public search endpoint is accessible without authentication")
    void testPublicEndpointAccessibleAnonymously() throws Exception {
        mockMvc.perform(get("/public/search"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Unauthenticated request to protected endpoint redirects to /login")
    void testProtectedEndpointRequiresAuth() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @DisplayName("Valid login as SUPER_ADMIN redirects to /admin/dashboard")
    void testValidAdminLoginRedirectsToAdminDashboard() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", "test_admin_auth")
                        .param("password", "Secret@123")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    @DisplayName("Valid login as LAND_OFFICER redirects to /officer/dashboard")
    void testValidOfficerLoginRedirectsToOfficerDashboard() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", "test_officer_auth")
                        .param("password", "Officer@123")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/officer/dashboard"));
    }

    @Test
    @DisplayName("Invalid password redirects to /login?error=true")
    void testInvalidLoginRedirectsToError() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", "test_admin_auth")
                        .param("password", "WrongPassword!")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));
    }

    @Test
    @DisplayName("Account gets locked after 5 consecutive failed login attempts")
    void testAccountLockAfterFiveFailures() throws Exception {
        for (int i = 1; i <= 4; i++) {
            mockMvc.perform(post("/login")
                            .param("username", "test_admin_auth")
                            .param("password", "WrongPassword")
                            .with(csrf()))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login?error=true"));
        }

        // 5th attempt locks the account
        mockMvc.perform(post("/login")
                        .param("username", "test_admin_auth")
                        .param("password", "WrongPassword")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?locked=true"));

        User user = userRepository.findByUsername("test_admin_auth").orElseThrow();
        assertFalse(user.isAccountNonLocked(), "Account should be locked after 5 failures");
    }

    @Test
    @WithMockUser(username = "officer", roles = {"LAND_OFFICER"})
    @DisplayName("LAND_OFFICER is denied access to /admin endpoints (HTTP 403)")
    void testRoleBasedAccessDeniedForOfficerOnAdminEndpoints() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST request without CSRF token is rejected with HTTP 403")
    void testCsrfProtectionEnforced() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", "test_admin_auth")
                        .param("password", "Secret@123"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Public user can access registration page without authentication")
    void testRegisterPageAccessibleWithoutAuth() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeExists("registerDTO"));
    }

    @Test
    @DisplayName("Citizen can successfully register public account with ROLE_PUBLIC_USER only")
    void testPublicUserRegistrationSuccess() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Citizen Public")
                        .param("username", "citizen_new_user")
                        .param("email", "citizen_new@example.com")
                        .param("phoneNumber", "9876543210")
                        .param("password", "CitizenPass@123")
                        .param("confirmPassword", "CitizenPass@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));

        User registered = userRepository.findByUsername("citizen_new_user").orElse(null);
        assertNotNull(registered);
        assertEquals("Citizen Public", registered.getFullName());
        assertTrue(registered.hasRole("ROLE_PUBLIC_USER"));
        assertFalse(registered.hasRole("ROLE_SUPER_ADMIN"));
        assertFalse(registered.hasRole("ROLE_LAND_OFFICER"));
        assertTrue(passwordEncoder.matches("CitizenPass@123", registered.getPassword()));
    }

    @Test
    @DisplayName("Registration fails when password confirmation does not match")
    void testPublicUserRegistrationPasswordMismatch() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Citizen Public")
                        .param("username", "citizen_mismatch")
                        .param("email", "mismatch@example.com")
                        .param("phoneNumber", "9876543210")
                        .param("password", "CitizenPass@123")
                        .param("confirmPassword", "DifferentPass@456"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeExists("errorMessage"));

        assertFalse(userRepository.existsByUsername("citizen_mismatch"));
    }
}
