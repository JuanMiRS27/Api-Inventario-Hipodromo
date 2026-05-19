package com.example.apiinventario.sales.domain.port.in;

import com.example.apiinventario.sales.domain.model.Sale;

import java.util.List;

public interface CreateSaleUseCase {
    Sale create(String customerName, Long createdByUserId, List<SaleLineCommand> lines);

    record SaleLineCommand(Long productId, int quantity) {
    }
}
