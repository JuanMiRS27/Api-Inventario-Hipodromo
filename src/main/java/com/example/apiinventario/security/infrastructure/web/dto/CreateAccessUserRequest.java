package com.example.apiinventario.security.infrastructure.web.dto;

import com.example.apiinventario.security.domain.model.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAccessUserRequest(
        @NotBlank @Size(max = 80) String username,
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(min = 6, max = 120) String password,
        UserRole role,
        boolean active
) {
}
