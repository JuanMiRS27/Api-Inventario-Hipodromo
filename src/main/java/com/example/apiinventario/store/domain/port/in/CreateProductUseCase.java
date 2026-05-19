package com.example.apiinventario.store.domain.port.in;

import com.example.apiinventario.store.domain.model.Product;

import java.math.BigDecimal;

public interface CreateProductUseCase {
    Product create(String name, String category, String description, BigDecimal unitPrice, int initialStock,
                   boolean active, Long createdByUserId);
}
