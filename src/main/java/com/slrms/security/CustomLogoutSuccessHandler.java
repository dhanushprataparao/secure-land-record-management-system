package com.slrms.security;

import com.slrms.entity.User;
import com.slrms.service.AuditService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomLogoutSuccessHandler implements LogoutSuccessHandler {

    private final AuditService auditService;

    public CustomLogoutSuccessHandler(AuditService auditService) {
        this.auditService = auditService;
    }

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
                                Authentication authentication) throws IOException, ServletException {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            User user = userDetails.getUser();
            String ipAddress = request.getRemoteAddr();
            auditService.log(user, "LOGOUT", "USER", user.getId().toString(),
                    "User logged out successfully from IP: " + ipAddress, null, null, ipAddress);
        }

        response.sendRedirect(request.getContextPath() + "/login?logout=true");
    }
}
