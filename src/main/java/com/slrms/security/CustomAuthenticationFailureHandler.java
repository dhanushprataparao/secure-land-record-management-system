package com.slrms.security;

import com.slrms.entity.User;
import com.slrms.repository.UserRepository;
import com.slrms.service.AuditService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private static final int MAX_FAILED_ATTEMPTS = 5;

    private final UserRepository userRepository;
    private final AuditService auditService;

    public CustomAuthenticationFailureHandler(UserRepository userRepository, AuditService auditService) {
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        String username = request.getParameter("username");
        String ipAddress = request.getRemoteAddr();

        boolean accountLocked = false;

        if (username != null && !username.isBlank()) {
            Optional<User> optionalUser = userRepository.findByUsername(username);
            if (optionalUser.isPresent()) {
                User user = optionalUser.get();
                if (user.isAccountNonLocked()) {
                    int newAttempts = user.getFailedLoginAttempts() + 1;
                    user.setFailedLoginAttempts(newAttempts);

                    if (newAttempts >= MAX_FAILED_ATTEMPTS) {
                        user.setAccountNonLocked(false);
                        user.setLockTime(LocalDateTime.now());
                        accountLocked = true;
                    }
                    userRepository.save(user);
                } else {
                    accountLocked = true;
                }

                auditService.log(user, "LOGIN_FAILURE", "USER", user.getId().toString(),
                        "Failed login attempt (" + user.getFailedLoginAttempts() + "/" + MAX_FAILED_ATTEMPTS +
                        ") from IP: " + ipAddress + (accountLocked ? " [ACCOUNT LOCKED]" : ""),
                        null, null, ipAddress);
            } else {
                auditService.log(null, "LOGIN_FAILURE", "USER", "UNKNOWN",
                        "Failed login attempt for unknown username '" + username + "' from IP: " + ipAddress,
                        null, null, ipAddress);
            }
        }

        if (accountLocked || exception instanceof LockedException) {
            response.sendRedirect(request.getContextPath() + "/login?locked=true");
        } else {
            response.sendRedirect(request.getContextPath() + "/login?error=true");
        }
    }
}
