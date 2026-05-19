package com.example.apiinventario.store.domain.port.out;

import com.example.apiinventario.store.domain.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepositoryPort {
    Product save(Product product);

    Optional<Product> findById(Long id);

    List<Product> findAll();
}
