package com.example.apiinventario.sales.domain.port.in;

import com.example.apiinventario.sales.domain.model.Sale;

import java.util.List;

public interface GetSaleUseCase {
    List<Sale> getAll();

    List<Sale> getByCreatorUserId(Long createdByUserId);
}
