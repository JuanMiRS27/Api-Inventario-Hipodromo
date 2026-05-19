package com.example.apiinventario.sales.application;

import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.sales.domain.model.Sale;
import com.example.apiinventario.sales.domain.model.SaleItem;
import com.example.apiinventario.sales.domain.port.in.CreateSaleUseCase;
import com.example.apiinventario.sales.domain.port.in.GetSaleUseCase;
import com.example.apiinventario.sales.domain.port.out.SaleRepositoryPort;
import com.example.apiinventario.security.domain.port.out.AccessUserRepositoryPort;
import com.example.apiinventario.store.domain.model.MovementType;
import com.example.apiinventario.store.domain.port.out.ProductStockPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class SaleService implements CreateSaleUseCase, GetSaleUseCase {

    private final SaleRepositoryPort saleRepositoryPort;
    private final ProductStockPort productStockPort;
    private final AccessUserRepositoryPort accessUserRepositoryPort;

    public SaleService(SaleRepositoryPort saleRepositoryPort,
                       ProductStockPort productStockPort,
                       AccessUserRepositoryPort accessUserRepositoryPort) {
        this.saleRepositoryPort = saleRepositoryPort;
        this.productStockPort = productStockPort;
        this.accessUserRepositoryPort = accessUserRepositoryPort;
    }

    @Override
    @Transactional
    public Sale create(String customerName, Long createdByUserId, List<SaleLineCommand> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new BusinessException("La venta debe tener al menos un item");
        }
        accessUserRepositoryPort.findById(createdByUserId)
                .orElseThrow(() -> new BusinessException("Usuario no encontrado con id " + createdByUserId));

        List<Long> productIds = lines.stream().map(SaleLineCommand::productId).toList();
        Map<Long, com.example.apiinventario.store.domain.model.Product> products = productStockPort.findProductsByIds(productIds);

        List<SaleItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (SaleLineCommand line : lines) {
            if (line.quantity() <= 0) {
                throw new BusinessException("Cantidad inválida para producto " + line.productId());
            }
            var product = products.get(line.productId());
            if (product.stock() < line.quantity()) {
                throw new BusinessException("Stock insuficiente para producto " + product.name());
            }
            BigDecimal subtotal = product.unitPrice().multiply(BigDecimal.valueOf(line.quantity()));
            total = total.add(subtotal);
            items.add(new SaleItem(null, product.id(), line.quantity(), product.unitPrice(), subtotal));
        }

        for (SaleItem item : items) {
            var product = products.get(item.productId());
            int newStock = product.stock() - item.quantity();
            productStockPort.updateProductStock(item.productId(), newStock);
            productStockPort.registerMovement(item.productId(), MovementType.SALIDA, item.quantity(),
                    "Salida por venta", createdByUserId);
        }

        Sale sale = new Sale(null, customerName, total, createdByUserId, OffsetDateTime.now(), items);
        return saleRepositoryPort.save(sale);
    }

    @Override
    public List<Sale> getAll() {
        return saleRepositoryPort.findAll();
    }

    @Override
    public List<Sale> getByCreatorUserId(Long createdByUserId) {
        return saleRepositoryPort.findByCreatedByUserId(createdByUserId);
    }
}
