package com.example.apiinventario.horse.infrastructure.web.dto;

import java.time.OffsetDateTime;

public record HorseRegistryMovementResponse(
        Long id,
        Long horseId,
        String horseName,
        String movementType,
        Integer quantity,
        String reason,
        Long performedByUserId,
        String performedByUsername,
        OffsetDateTime movementDate
) {
}
