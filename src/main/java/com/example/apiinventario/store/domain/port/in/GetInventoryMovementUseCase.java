package com.example.apiinventario.store.domain.port.in;

import com.example.apiinventario.store.domain.model.InventoryMovement;

import java.util.List;

public interface GetInventoryMovementUseCase {
    List<InventoryMovement> getAllMovements();
}
