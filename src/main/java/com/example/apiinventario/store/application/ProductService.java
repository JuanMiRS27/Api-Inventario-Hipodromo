package com.example.apiinventario.store.application;

import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.security.domain.port.out.AccessUserRepositoryPort;
import com.example.apiinventario.store.domain.model.InventoryMovement;
import com.example.apiinventario.store.domain.model.MovementType;
import com.example.apiinventario.store.domain.model.Product;
import com.example.apiinventario.store.domain.port.in.AdjustStockUseCase;
import com.example.apiinventario.store.domain.port.in.CreateProductUseCase;
import com.example.apiinventario.store.domain.port.in.GetInventoryMovementUseCase;
import com.example.apiinventario.store.domain.port.in.GetProductUseCase;
import com.example.apiinventario.store.domain.port.out.InventoryMovementRepositoryPort;
import com.example.apiinventario.store.domain.port.out.ProductRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class ProductService implements CreateProductUseCase, GetProductUseCase, AdjustStockUseCase, GetInventoryMovementUseCase {

    private final ProductRepositoryPort productRepositoryPort;
    private final InventoryMovementRepositoryPort movementRepositoryPort;
    private final AccessUserRepositoryPort accessUserRepositoryPort;

    public ProductService(ProductRepositoryPort productRepositoryPort,
                          InventoryMovementRepositoryPort movementRepositoryPort,
                          AccessUserRepositoryPort accessUserRepositoryPort) {
        this.productRepositoryPort = productRepositoryPort;
        this.movementRepositoryPort = movementRepositoryPort;
        this.accessUserRepositoryPort = accessUserRepositoryPort;
    }

    @Override
    @Transactional
    public Product create(String name, String category, String description, BigDecimal unitPrice, int initialStock,
                          boolean active, Long createdByUserId) {
        ensureUserExists(createdByUserId);
        if (initialStock < 0) {
            throw new BusinessException("El stock inicial no puede ser negativo");
        }
        Product productToCreate = new Product(null, name, category, description, unitPrice, initialStock, active, false, createdByUserId, OffsetDateTime.now());
        Product saved = productRepositoryPort.save(productToCreate);
        if (initialStock > 0) {
            movementRepositoryPort.save(new InventoryMovement(
                    null, saved.id(), MovementType.ENTRADA, initialStock, "Stock inicial", createdByUserId, OffsetDateTime.now()
            ));
        }
        return saved;
    }

    @Override
    public List<Product> getAll() {
        return productRepositoryPort.findAll();
    }

    @Override
    @Transactional
    public InventoryMovement adjustStock(Long productId, MovementType type, int quantity, String reason, Long performedByUserId) {
        ensureUserExists(performedByUserId);
        if (quantity <= 0) {
            throw new BusinessException("La cantidad debe ser mayor a 0");
        }
        Product product = productRepositoryPort.findById(productId)
                .orElseThrow(() -> new BusinessException("Producto no encontrado con id " + productId));

        int newStock = switch (type) {
            case ENTRADA, AJUSTE -> product.stock() + quantity;
            case SALIDA -> product.stock() - quantity;
        };
        if (newStock < 0) {
            throw new BusinessException("Stock insuficiente para realizar la salida");
        }

        Product updated = new Product(
                product.id(), product.name(), product.category(), product.description(), product.unitPrice(),
                newStock, product.active(), product.hasPhoto(), product.createdByUserId(), product.createdAt()
        );
        productRepositoryPort.save(updated);
        return movementRepositoryPort.save(new InventoryMovement(
                null, productId, type, quantity, reason, performedByUserId, OffsetDateTime.now()
        ));
    }

    @Override
    public List<InventoryMovement> getAllMovements() {
        return movementRepositoryPort.findAll();
    }

    private void ensureUserExists(Long userId) {
        accessUserRepositoryPort.findById(userId)
                .orElseThrow(() -> new BusinessException("Usuario no encontrado con id " + userId));
    }
}
