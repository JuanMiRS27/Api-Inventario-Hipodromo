package com.example.apiinventario.store.infrastructure.persistence;

import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.security.infrastructure.persistence.SpringDataAccessUserRepository;
import com.example.apiinventario.store.domain.model.InventoryMovement;
import com.example.apiinventario.store.domain.port.out.InventoryMovementRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InventoryMovementPersistenceAdapter implements InventoryMovementRepositoryPort {

    private final SpringDataInventoryMovementRepository repository;
    private final SpringDataProductRepository productRepository;
    private final SpringDataAccessUserRepository accessUserRepository;
    private final InventoryMovementMapper mapper;

    public InventoryMovementPersistenceAdapter(SpringDataInventoryMovementRepository repository,
                                              SpringDataProductRepository productRepository,
                                              SpringDataAccessUserRepository accessUserRepository,
                                              InventoryMovementMapper mapper) {
        this.repository = repository;
        this.productRepository = productRepository;
        this.accessUserRepository = accessUserRepository;
        this.mapper = mapper;
    }

    @Override
    public InventoryMovement save(InventoryMovement movement) {
        var product = productRepository.findById(movement.productId())
                .orElseThrow(() -> new BusinessException("Producto no encontrado con id " + movement.productId()));
        var performedBy = accessUserRepository.findById(movement.performedByUserId())
                .orElseThrow(() -> new BusinessException("Usuario no encontrado con id " + movement.performedByUserId()));
        return mapper.toDomain(repository.save(mapper.toEntity(movement, product, performedBy)));
    }

    @Override
    public List<InventoryMovement> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }
}
