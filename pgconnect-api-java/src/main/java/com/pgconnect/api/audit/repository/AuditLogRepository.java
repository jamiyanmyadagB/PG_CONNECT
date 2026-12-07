package com.pgconnect.api.audit.repository;

import com.pgconnect.api.audit.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AuditLogRepository extends JpaRepository<AuditLog, String> {
    List<AuditLog> findByPgId(String pgId);
    List<AuditLog> findByUserId(String userId);
    List<AuditLog> findByTargetType(String targetType);
}