package com.slrms.security;

import com.slrms.entity.User;
import com.slrms.repository.UserRepository;
import com.slrms.service.AuditService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collection;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final AuditService auditService;

    public CustomAuthenticationSuccessHandler(UserRepository userRepository, AuditService auditService) {
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userDetails.getUser();

        // Reset failed login attempts and record last login timestamp
        user.setFailedLoginAttempts(0);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        // Record audit event
        String ipAddress = request.getRemoteAddr();
        auditService.log(user, "LOGIN_SUCCESS", "USER", user.getId().toString(),
                "User logged in successfully from IP: " + ipAddress, null, null, ipAddress);

        // Role-based redirection
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        String targetUrl = determineTargetUrl(authorities);

        response.sendRedirect(request.getContextPath() + targetUrl);
    }

    private String determineTargetUrl(Collection<? extends GrantedAuthority> authorities) {
        for (GrantedAuthority authority : authorities) {
            String role = authority.getAuthority();
            if ("ROLE_SUPER_ADMIN".equals(role)) {
                return "/admin/dashboard";
            } else if ("ROLE_LAND_OFFICER".equals(role)) {
                return "/officer/dashboard";
            } else if ("ROLE_APPROVING_OFFICER".equals(role)) {
                return "/approvals/dashboard";
            } else if ("ROLE_PUBLIC_USER".equals(role)) {
                return "/public/search";
            }
        }
        return "/public/search";
    }
}
