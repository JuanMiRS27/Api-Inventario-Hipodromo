package com.example.apiinventario.sales.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record Sale(
        Long id,
        String customerName,
        BigDecimal total,
        Long createdByUserId,
        OffsetDateTime saleDate,
        List<SaleItem> items
) {
}
