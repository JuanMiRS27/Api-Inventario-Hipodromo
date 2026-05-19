package com.example.apiinventario.store.infrastructure.web.dto;

import com.example.apiinventario.store.domain.model.MovementType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AdjustStockRequest(
        @NotNull MovementType movementType,
        @Min(1) int quantity,
        @NotBlank @Size(max = 240) String reason,
        @NotNull Long performedByUserId
) {
}
