package com.slrms.service;

import com.slrms.entity.AuditLog;
import com.slrms.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditService {

    void log(User user, String action, String entityType, String entityId, String description);

    void log(User user, String action, String entityType, String entityId, String description, String previousValue, String newValue, String ipAddress);

    void logSystemEvent(String action, String description);

    Page<AuditLog> getLogs(String action, String entityType, String username, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    List<AuditLog> getRecentLogs();

    List<String> getDistinctActions();

    List<String> getDistinctEntityTypes();
}
