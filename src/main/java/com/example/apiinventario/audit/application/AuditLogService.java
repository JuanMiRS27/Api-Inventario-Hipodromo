package com.example.apiinventario.audit.application;

import com.example.apiinventario.audit.infrastructure.persistence.SpringDataAuditLogRepository;
import com.example.apiinventario.audit.infrastructure.persistence.entity.AuditLogEntity;
import com.example.apiinventario.security.infrastructure.persistence.SpringDataAccessUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class AuditLogService {

    private final SpringDataAuditLogRepository repository;
    private final SpringDataAccessUserRepository userRepository;

    public AuditLogService(SpringDataAuditLogRepository repository, SpringDataAccessUserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public void log(Authentication authentication, String action, String entityType, Long entityId, String details) {
        if (authentication == null) {
            return;
        }
        String email = authentication.getName();
        userRepository.findByEmail(email).ifPresent(user -> {
            AuditLogEntity log = new AuditLogEntity();
            log.setUsername(user.getUsername());
            log.setRole(user.getRole().name());
            log.setAction(action);
            log.setEntityType(entityType);
            log.setEntityId(entityId);
            log.setDetails(details);
            log.setActionDate(OffsetDateTime.now());
            repository.save(log);
        });
    }

    public List<AuditLogEntity> getOperatorAndAdminLogs() {
        return repository.findTop100ByRoleInOrderByActionDateDesc(List.of("OPERADOR", "ADMIN"));
    }
}
