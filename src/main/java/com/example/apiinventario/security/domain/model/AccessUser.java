package com.example.apiinventario.security.domain.model;

import java.time.OffsetDateTime;

public record AccessUser(
        Long id,
        String username,
        String email,
        String passwordHash,
        UserRole role,
        boolean active,
        OffsetDateTime createdAt
) {
}
