package com.example.apiinventario.store.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record Product(
        Long id,
        String name,
        String category,
        String description,
        BigDecimal unitPrice,
        int stock,
        boolean active,
        boolean hasPhoto,
        Long createdByUserId,
        OffsetDateTime createdAt
) {
}
