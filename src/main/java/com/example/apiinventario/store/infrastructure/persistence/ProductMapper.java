package com.example.apiinventario.store.infrastructure.persistence;

import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import com.example.apiinventario.store.domain.model.Product;
import com.example.apiinventario.store.infrastructure.persistence.entity.ProductEntity;
import com.example.apiinventario.store.infrastructure.storage.ProductImageStorage;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    private final ProductImageStorage productImageStorage;

    public ProductMapper(ProductImageStorage productImageStorage) {
        this.productImageStorage = productImageStorage;
    }

    ProductEntity toEntity(Product product, AccessUserEntity createdBy) {
        ProductEntity entity = new ProductEntity();
        entity.setId(product.id());
        entity.setName(product.name());
        entity.setCategory(product.category());
        entity.setDescription(product.description());
        entity.setUnitPrice(product.unitPrice());
        entity.setStock(product.stock());
        entity.setActive(product.active());
        entity.setCreatedBy(createdBy);
        entity.setCreatedAt(product.createdAt());
        return entity;
    }

    Product toDomain(ProductEntity entity) {
        return new Product(
                entity.getId(),
                entity.getName(),
                entity.getCategory(),
                entity.getDescription(),
                entity.getUnitPrice(),
                entity.getStock(),
                entity.isActive(),
                hasPhoto(entity),
                entity.getCreatedBy().getId(),
                entity.getCreatedAt()
        );
    }

    private boolean hasPhoto(ProductEntity entity) {
        boolean inDatabase = entity.getPhoto() != null && entity.getPhoto().length > 0;
        return inDatabase || productImageStorage.exists(entity.getId(), entity.getName());
    }
}
