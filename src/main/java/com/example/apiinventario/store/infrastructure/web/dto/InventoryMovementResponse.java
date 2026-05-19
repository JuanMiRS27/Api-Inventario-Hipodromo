package com.example.apiinventario.store.infrastructure.web.dto;

import com.example.apiinventario.store.domain.model.MovementType;

import java.time.OffsetDateTime;

public record InventoryMovementResponse(
        Long id,
        Long productId,
        MovementType movementType,
        int quantity,
        String reason,
        Long performedByUserId,
        OffsetDateTime movementDate
) {
}
