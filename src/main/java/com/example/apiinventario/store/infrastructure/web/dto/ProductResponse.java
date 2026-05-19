package com.example.apiinventario.store.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ProductResponse(
        Long id,
        String name,
        String category,
        String description,
        BigDecimal unitPrice,
        int stock,
        boolean active,
        boolean hasPhoto,
        String photoUrl,
        Long createdByUserId,
        OffsetDateTime createdAt
) {
}
