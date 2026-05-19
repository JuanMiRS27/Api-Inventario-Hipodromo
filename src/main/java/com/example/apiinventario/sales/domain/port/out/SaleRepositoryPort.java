package com.example.apiinventario.sales.domain.port.out;

import com.example.apiinventario.sales.domain.model.Sale;

import java.util.List;

public interface SaleRepositoryPort {
    Sale save(Sale sale);

    List<Sale> findAll();

    List<Sale> findByCreatedByUserId(Long createdByUserId);
}
