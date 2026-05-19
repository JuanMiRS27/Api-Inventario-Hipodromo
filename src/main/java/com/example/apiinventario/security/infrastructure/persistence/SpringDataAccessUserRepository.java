package com.example.apiinventario.security.infrastructure.persistence;

import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataAccessUserRepository extends JpaRepository<AccessUserEntity, Long> {
    Optional<AccessUserEntity> findByEmail(String email);

    Optional<AccessUserEntity> findByUsername(String username);
}
