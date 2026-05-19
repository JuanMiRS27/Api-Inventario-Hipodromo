package com.example.apiinventario.security.infrastructure.web.dto;

import com.example.apiinventario.security.domain.model.UserRole;

import java.time.OffsetDateTime;

public record AccessUserResponse(
        Long id,
        String username,
        String email,
        UserRole role,
        boolean active,
        OffsetDateTime createdAt
) {
}
