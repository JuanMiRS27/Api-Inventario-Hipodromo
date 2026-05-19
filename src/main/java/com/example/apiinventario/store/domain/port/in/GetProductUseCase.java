package com.example.apiinventario.store.domain.port.in;

import com.example.apiinventario.store.domain.model.Product;

import java.util.List;

public interface GetProductUseCase {
    List<Product> getAll();
}
