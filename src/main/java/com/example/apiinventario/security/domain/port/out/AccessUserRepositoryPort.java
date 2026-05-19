package com.example.apiinventario.security.domain.port.out;

import com.example.apiinventario.security.domain.model.AccessUser;

import java.util.List;
import java.util.Optional;

public interface AccessUserRepositoryPort {
    AccessUser save(AccessUser user);

    Optional<AccessUser> findById(Long id);

    Optional<AccessUser> findByEmail(String email);

    Optional<AccessUser> findByUsername(String username);

    List<AccessUser> findAll();

    void deleteById(Long id);
}
