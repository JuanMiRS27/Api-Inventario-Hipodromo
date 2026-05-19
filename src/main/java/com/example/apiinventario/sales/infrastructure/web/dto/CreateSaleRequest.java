package com.example.apiinventario.sales.infrastructure.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateSaleRequest(
        @NotBlank String customerName,
        @NotNull Long createdByUserId,
        @NotEmpty List<@Valid SaleLineRequest> lines
) {
}
