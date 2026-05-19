package com.example.apiinventario.sales.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record SaleResponse(
        Long id,
        String customerName,
        BigDecimal total,
        Long createdByUserId,
        OffsetDateTime saleDate,
        List<SaleItemResponse> items
) {
}
