package com.example.apiinventario.security.domain.port.in;

import com.example.apiinventario.security.domain.model.AccessUser;
import com.example.apiinventario.security.domain.model.UserRole;

public interface CreateAccessUserUseCase {
    AccessUser create(String username, String email, String rawPassword, UserRole role, boolean active);
}
