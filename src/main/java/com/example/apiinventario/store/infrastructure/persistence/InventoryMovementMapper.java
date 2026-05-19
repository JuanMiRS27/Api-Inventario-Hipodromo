package com.example.apiinventario.store.infrastructure.persistence;

import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import com.example.apiinventario.store.domain.model.InventoryMovement;
import com.example.apiinventario.store.infrastructure.persistence.entity.InventoryMovementEntity;
import com.example.apiinventario.store.infrastructure.persistence.entity.ProductEntity;
import org.springframework.stereotype.Component;

@Component
public class InventoryMovementMapper {

    InventoryMovementEntity toEntity(InventoryMovement movement, ProductEntity product, AccessUserEntity performedBy) {
        InventoryMovementEntity entity = new InventoryMovementEntity();
        entity.setId(movement.id());
        entity.setProduct(product);
        entity.setMovementType(movement.movementType());
        entity.setQuantity(movement.quantity());
        entity.setReason(movement.reason());
        entity.setPerformedBy(performedBy);
        entity.setMovementDate(movement.movementDate());
        return entity;
    }

    InventoryMovement toDomain(InventoryMovementEntity entity) {
        return new InventoryMovement(
                entity.getId(),
                entity.getProduct().getId(),
                entity.getMovementType(),
                entity.getQuantity(),
                entity.getReason(),
                entity.getPerformedBy().getId(),
                entity.getMovementDate()
        );
    }
}
