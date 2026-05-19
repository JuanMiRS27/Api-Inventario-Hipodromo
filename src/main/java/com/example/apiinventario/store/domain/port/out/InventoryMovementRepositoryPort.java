package com.example.apiinventario.store.domain.port.out;

import com.example.apiinventario.store.domain.model.InventoryMovement;

import java.util.List;

public interface InventoryMovementRepositoryPort {
    InventoryMovement save(InventoryMovement movement);

    List<InventoryMovement> findAll();
}
