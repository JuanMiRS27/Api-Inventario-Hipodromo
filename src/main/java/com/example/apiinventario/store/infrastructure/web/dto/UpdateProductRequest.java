package com.example.apiinventario.store.infrastructure.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateProductRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 80) String category,
        @Size(max = 300) String description,
        @NotNull @DecimalMin(value = "0.01") BigDecimal unitPrice,
        boolean active
) {
}
