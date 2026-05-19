package com.example.apiinventario.sales.infrastructure.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SaleLineRequest(
        @NotNull Long productId,
        @Min(1) int quantity
) {
}
