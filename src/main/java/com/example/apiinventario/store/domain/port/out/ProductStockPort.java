package com.example.apiinventario.store.domain.port.out;

import com.example.apiinventario.store.domain.model.MovementType;
import com.example.apiinventario.store.domain.model.Product;

import java.util.Map;

public interface ProductStockPort {
    Map<Long, Product> findProductsByIds(Iterable<Long> ids);

    void updateProductStock(Long productId, int newStock);

    void registerMovement(Long productId, MovementType movementType, int quantity, String reason, Long performedByUserId);
}
