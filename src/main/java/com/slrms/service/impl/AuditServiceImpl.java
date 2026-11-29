package com.slrms.service.impl;

import com.slrms.entity.AuditLog;
import com.slrms.entity.User;
import com.slrms.repository.AuditLogRepository;
import com.slrms.service.AuditService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;

@Service
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    @Transactional
    public void log(User user, String action, String entityType, String entityId, String description) {
        log(user, action, entityType, entityId, description, null, null, null);
    }

    @Override
    @Transactional
    public void log(User user, String action, String entityType, String entityId, String description,
                    String previousValue, String newValue, String ipAddress) {
        String username = user != null ? user.getUsername() : "SYSTEM";
        String userRole = user != null ? user.getPrimaryRoleName() : "SYSTEM";

        String eventHash = computeSha256(username + "|" + action + "|" + entityType + "|" + entityId + "|" + System.currentTimeMillis());

        AuditLog auditLog = AuditLog.builder()
                .user(user)
                .username(username)
                .userRole(userRole)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .previousValue(previousValue)
                .newValue(newValue)
                .ipAddress(ipAddress != null ? ipAddress : "127.0.0.1")
                .eventHash(eventHash)
                .build();

        auditLogRepository.save(auditLog);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logSystemEvent(String action, String description) {
        log(null, action, "SYSTEM", "0", description);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> getLogs(String action, String entityType, String username,
                                   LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return auditLogRepository.searchLogs(action, entityType, username, startDate, endDate, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getRecentLogs() {
        return auditLogRepository.findTop10ByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getDistinctActions() {
        return auditLogRepository.findDistinctActions();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getDistinctEntityTypes() {
        return auditLogRepository.findDistinctEntityTypes();
    }

    private String computeSha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }
}
