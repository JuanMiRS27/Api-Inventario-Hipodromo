package com.example.apiinventario.sales.infrastructure.persistence;

import com.example.apiinventario.sales.domain.model.Sale;
import com.example.apiinventario.sales.domain.model.SaleItem;
import com.example.apiinventario.sales.infrastructure.persistence.entity.SaleEntity;
import com.example.apiinventario.sales.infrastructure.persistence.entity.SaleItemEntity;
import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import com.example.apiinventario.store.infrastructure.persistence.entity.ProductEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SaleMapper {

    SaleEntity toEntity(Sale sale, AccessUserEntity createdBy, List<ProductEntity> products) {
        SaleEntity entity = new SaleEntity();
        entity.setId(sale.id());
        entity.setCustomerName(sale.customerName());
        entity.setTotal(sale.total());
        entity.setCreatedBy(createdBy);
        entity.setSaleDate(sale.saleDate());

        List<SaleItemEntity> saleItemEntities = sale.items().stream().map(item -> {
            SaleItemEntity itemEntity = new SaleItemEntity();
            itemEntity.setId(item.id());
            itemEntity.setSale(entity);
            ProductEntity product = products.stream().filter(p -> p.getId().equals(item.productId())).findFirst().orElseThrow();
            itemEntity.setProduct(product);
            itemEntity.setQuantity(item.quantity());
            itemEntity.setUnitPrice(item.unitPrice());
            itemEntity.setSubtotal(item.subtotal());
            return itemEntity;
        }).toList();
        entity.getItems().addAll(saleItemEntities);
        return entity;
    }

    Sale toDomain(SaleEntity entity) {
        List<SaleItem> items = entity.getItems().stream().map(item -> new SaleItem(
                item.getId(),
                item.getProduct().getId(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal()
        )).toList();
        return new Sale(
                entity.getId(),
                entity.getCustomerName(),
                entity.getTotal(),
                entity.getCreatedBy().getId(),
                entity.getSaleDate(),
                items
        );
    }
}
