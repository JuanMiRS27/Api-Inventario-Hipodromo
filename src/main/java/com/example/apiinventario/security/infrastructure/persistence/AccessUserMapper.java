package com.example.apiinventario.security.infrastructure.persistence;

import com.example.apiinventario.security.domain.model.AccessUser;
import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import org.springframework.stereotype.Component;

@Component
public class AccessUserMapper {

    AccessUserEntity toEntity(AccessUser user) {
        AccessUserEntity entity = new AccessUserEntity();
        entity.setId(user.id());
        entity.setUsername(user.username());
        entity.setEmail(user.email());
        entity.setPasswordHash(user.passwordHash());
        entity.setRole(user.role());
        entity.setActive(user.active());
        entity.setCreatedAt(user.createdAt());
        return entity;
    }

    AccessUser toDomain(AccessUserEntity entity) {
        return new AccessUser(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getPasswordHash(),
                entity.getRole(),
                entity.isActive(),
                entity.getCreatedAt()
        );
    }
}
