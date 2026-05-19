package com.example.apiinventario.security.infrastructure.auth.dto;

import com.example.apiinventario.security.domain.model.UserRole;

public record AuthResponse(
        String token,
        Long userId,
        String username,
        String email,
        UserRole role
) {
}
