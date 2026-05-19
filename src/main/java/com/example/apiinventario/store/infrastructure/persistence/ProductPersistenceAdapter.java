package com.example.apiinventario.store.infrastructure.persistence;

import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.security.infrastructure.persistence.SpringDataAccessUserRepository;
import com.example.apiinventario.store.domain.model.Product;
import com.example.apiinventario.store.domain.port.out.ProductRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ProductPersistenceAdapter implements ProductRepositoryPort {

    private final SpringDataProductRepository repository;
    private final SpringDataAccessUserRepository accessUserRepository;
    private final ProductMapper mapper;

    public ProductPersistenceAdapter(SpringDataProductRepository repository,
                                    SpringDataAccessUserRepository accessUserRepository,
                                    ProductMapper mapper) {
        this.repository = repository;
        this.accessUserRepository = accessUserRepository;
        this.mapper = mapper;
    }

    @Override
    public Product save(Product product) {
        var createdBy = accessUserRepository.findById(product.createdByUserId())
                .orElseThrow(() -> new BusinessException("Usuario no encontrado con id " + product.createdByUserId()));
        var entity = product.id() == null
                ? mapper.toEntity(product, createdBy)
                : repository.findById(product.id())
                    .map(existing -> {
                        existing.setName(product.name());
                        existing.setCategory(product.category());
                        existing.setDescription(product.description());
                        existing.setUnitPrice(product.unitPrice());
                        existing.setStock(product.stock());
                        existing.setActive(product.active());
                        existing.setCreatedBy(createdBy);
                        existing.setCreatedAt(product.createdAt());
                        return existing;
                    })
                    .orElseGet(() -> mapper.toEntity(product, createdBy));
        return mapper.toDomain(repository.save(entity));
    }

    @Override
    public Optional<Product> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Product> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }
}
