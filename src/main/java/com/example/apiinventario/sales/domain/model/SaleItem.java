package com.example.apiinventario.sales.domain.model;

import java.math.BigDecimal;

public record SaleItem(
        Long id,
        Long productId,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {
}
