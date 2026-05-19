package com.example.apiinventario.store.infrastructure.persistence;

import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.store.domain.model.InventoryMovement;
import com.example.apiinventario.store.domain.model.MovementType;
import com.example.apiinventario.store.domain.model.Product;
import com.example.apiinventario.store.domain.port.out.InventoryMovementRepositoryPort;
import com.example.apiinventario.store.domain.port.out.ProductRepositoryPort;
import com.example.apiinventario.store.domain.port.out.ProductStockPort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
public class ProductStockAdapter implements ProductStockPort {

    private final ProductRepositoryPort productRepositoryPort;
    private final InventoryMovementRepositoryPort movementRepositoryPort;

    public ProductStockAdapter(ProductRepositoryPort productRepositoryPort,
                               InventoryMovementRepositoryPort movementRepositoryPort) {
        this.productRepositoryPort = productRepositoryPort;
        this.movementRepositoryPort = movementRepositoryPort;
    }

    @Override
    public Map<Long, Product> findProductsByIds(Iterable<Long> ids) {
        Map<Long, Product> products = new HashMap<>();
        for (Long id : ids) {
            Product product = productRepositoryPort.findById(id)
                    .orElseThrow(() -> new BusinessException("Producto no encontrado con id " + id));
            products.put(id, product);
        }
        return products;
    }

    @Override
    @Transactional
    public void updateProductStock(Long productId, int newStock) {
        Product product = productRepositoryPort.findById(productId)
                .orElseThrow(() -> new BusinessException("Producto no encontrado con id " + productId));
        Product updated = new Product(
                product.id(), product.name(), product.category(), product.description(), product.unitPrice(),
                newStock, product.active(), product.hasPhoto(), product.createdByUserId(), product.createdAt()
        );
        productRepositoryPort.save(updated);
    }

    @Override
    @Transactional
    public void registerMovement(Long productId, MovementType movementType, int quantity, String reason, Long performedByUserId) {
        movementRepositoryPort.save(new InventoryMovement(
                null, productId, movementType, quantity, reason, performedByUserId, OffsetDateTime.now()
        ));
    }
}
