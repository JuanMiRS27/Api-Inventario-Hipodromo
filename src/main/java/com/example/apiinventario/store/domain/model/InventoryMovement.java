package com.example.apiinventario.store.domain.model;

import java.time.OffsetDateTime;

public record InventoryMovement(
        Long id,
        Long productId,
        MovementType movementType,
        int quantity,
        String reason,
        Long performedByUserId,
        OffsetDateTime movementDate
) {
}
