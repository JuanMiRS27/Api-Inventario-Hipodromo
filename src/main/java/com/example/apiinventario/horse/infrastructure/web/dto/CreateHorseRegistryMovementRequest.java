package com.example.apiinventario.horse.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateHorseRegistryMovementRequest(
        @NotNull
        @Pattern(regexp = "ENTRADA|SALIDA", message = "movementType debe ser ENTRADA o SALIDA")
        String movementType,
        @NotBlank
        String reason,
        @NotNull
        Long performedByUserId
) {
}
