package com.example.apiinventario.store.domain.port.in;

import com.example.apiinventario.store.domain.model.InventoryMovement;
import com.example.apiinventario.store.domain.model.MovementType;

public interface AdjustStockUseCase {
    InventoryMovement adjustStock(Long productId, MovementType type, int quantity, String reason, Long performedByUserId);
}
