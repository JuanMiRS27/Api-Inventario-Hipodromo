package com.example.apiinventario.audit.infrastructure.persistence;

import com.example.apiinventario.audit.infrastructure.persistence.entity.AuditLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataAuditLogRepository extends JpaRepository<AuditLogEntity, Long> {
    List<AuditLogEntity> findTop100ByRoleInOrderByActionDateDesc(List<String> roles);
}
