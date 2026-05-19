package com.example.apiinventario.security.application;

import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.horse.infrastructure.persistence.SpringDataHorseRepository;
import com.example.apiinventario.sales.infrastructure.persistence.SpringDataSaleRepository;
import com.example.apiinventario.security.domain.model.AccessUser;
import com.example.apiinventario.security.domain.model.UserRole;
import com.example.apiinventario.security.domain.port.in.CreateAccessUserUseCase;
import com.example.apiinventario.security.domain.port.in.GetAccessUserUseCase;
import com.example.apiinventario.security.domain.port.out.AccessUserRepositoryPort;
import com.example.apiinventario.store.infrastructure.persistence.SpringDataInventoryMovementRepository;
import com.example.apiinventario.store.infrastructure.persistence.SpringDataProductRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class AccessUserService implements CreateAccessUserUseCase, GetAccessUserUseCase {

    private final AccessUserRepositoryPort repositoryPort;
    private final PasswordEncoder passwordEncoder;
    private final SpringDataHorseRepository horseRepository;
    private final SpringDataProductRepository productRepository;
    private final SpringDataInventoryMovementRepository inventoryMovementRepository;
    private final SpringDataSaleRepository saleRepository;

    public AccessUserService(AccessUserRepositoryPort repositoryPort,
                             PasswordEncoder passwordEncoder,
                             SpringDataHorseRepository horseRepository,
                             SpringDataProductRepository productRepository,
                             SpringDataInventoryMovementRepository inventoryMovementRepository,
                             SpringDataSaleRepository saleRepository) {
        this.repositoryPort = repositoryPort;
        this.passwordEncoder = passwordEncoder;
        this.horseRepository = horseRepository;
        this.productRepository = productRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.saleRepository = saleRepository;
    }

    @Override
    public AccessUser create(String username, String email, String rawPassword, UserRole role, boolean active) {
        repositoryPort.findByEmail(email).ifPresent(existing -> {
            throw new BusinessException("Ya existe un usuario con email " + email);
        });
        repositoryPort.findByUsername(username).ifPresent(existing -> {
            throw new BusinessException("Ya existe un usuario con username " + username);
        });
        AccessUser user = new AccessUser(
                null, username, email, passwordEncoder.encode(rawPassword), role, active, OffsetDateTime.now()
        );
        return repositoryPort.save(user);
    }

    @Override
    public List<AccessUser> getAll() {
        return repositoryPort.findAll();
    }

    public AccessUser update(Long id, String username, String email, UserRole role, boolean active) {
        AccessUser current = repositoryPort.findById(id)
                .orElseThrow(() -> new BusinessException("Usuario no encontrado con id " + id));
        repositoryPort.findByEmail(email).ifPresent(found -> {
            if (!found.id().equals(id)) {
                throw new BusinessException("Ya existe otro usuario con email " + email);
            }
        });
        repositoryPort.findByUsername(username).ifPresent(found -> {
            if (!found.id().equals(id)) {
                throw new BusinessException("Ya existe otro usuario con username " + username);
            }
        });
        AccessUser updated = new AccessUser(
                current.id(),
                username,
                email,
                current.passwordHash(),
                role,
                active,
                current.createdAt()
        );
        return repositoryPort.save(updated);
    }

    @Transactional
    public void delete(Long id, Long actorUserId) {
        AccessUser target = repositoryPort.findById(id)
                .orElseThrow(() -> new BusinessException("Usuario no encontrado con id " + id));
        repositoryPort.findById(actorUserId)
                .orElseThrow(() -> new BusinessException("Usuario autenticado no encontrado"));

        if (target.id().equals(actorUserId)) {
            throw new BusinessException("No puedes eliminar tu propio usuario");
        }

        horseRepository.reassignOwner(id, actorUserId);
        productRepository.reassignOwner(id, actorUserId);
        inventoryMovementRepository.reassignUser(id, actorUserId);
        saleRepository.reassignOwner(id, actorUserId);
        repositoryPort.deleteById(id);
    }
}
