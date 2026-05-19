package com.example.apiinventario.security.infrastructure.persistence;

import com.example.apiinventario.security.domain.model.AccessUser;
import com.example.apiinventario.security.domain.port.out.AccessUserRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class AccessUserPersistenceAdapter implements AccessUserRepositoryPort {

    private final SpringDataAccessUserRepository repository;
    private final AccessUserMapper mapper;

    public AccessUserPersistenceAdapter(SpringDataAccessUserRepository repository, AccessUserMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public AccessUser save(AccessUser user) {
        return mapper.toDomain(repository.save(mapper.toEntity(user)));
    }

    @Override
    public Optional<AccessUser> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<AccessUser> findByEmail(String email) {
        return repository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public Optional<AccessUser> findByUsername(String username) {
        return repository.findByUsername(username).map(mapper::toDomain);
    }

    @Override
    public List<AccessUser> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
