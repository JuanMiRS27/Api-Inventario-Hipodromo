package com.example.apiinventario.audit.infrastructure.web.dto;

import java.time.OffsetDateTime;

public record AuditLogResponse(
        Long id,
        String username,
        String role,
        String action,
        String entityType,
        Long entityId,
        String details,
        OffsetDateTime actionDate
) {
}
