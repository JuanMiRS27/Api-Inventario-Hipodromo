package com.example.apiinventario.sales.infrastructure.persistence;

import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.sales.domain.model.Sale;
import com.example.apiinventario.sales.domain.port.out.SaleRepositoryPort;
import com.example.apiinventario.security.infrastructure.persistence.SpringDataAccessUserRepository;
import com.example.apiinventario.store.infrastructure.persistence.SpringDataProductRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SalePersistenceAdapter implements SaleRepositoryPort {

    private final SpringDataSaleRepository saleRepository;
    private final SpringDataAccessUserRepository accessUserRepository;
    private final SpringDataProductRepository productRepository;
    private final SaleMapper mapper;

    public SalePersistenceAdapter(SpringDataSaleRepository saleRepository,
                                  SpringDataAccessUserRepository accessUserRepository,
                                  SpringDataProductRepository productRepository,
                                  SaleMapper mapper) {
        this.saleRepository = saleRepository;
        this.accessUserRepository = accessUserRepository;
        this.productRepository = productRepository;
        this.mapper = mapper;
    }

    @Override
    public Sale save(Sale sale) {
        var createdBy = accessUserRepository.findById(sale.createdByUserId())
                .orElseThrow(() -> new BusinessException("Usuario no encontrado con id " + sale.createdByUserId()));
        var products = sale.items().stream().map(item ->
                productRepository.findById(item.productId())
                        .orElseThrow(() -> new BusinessException("Producto no encontrado con id " + item.productId()))
        ).toList();
        return mapper.toDomain(saleRepository.save(mapper.toEntity(sale, createdBy, products)));
    }

    @Override
    public List<Sale> findAll() {
        return saleRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Sale> findByCreatedByUserId(Long createdByUserId) {
        return saleRepository.findByCreatedBy_IdOrderBySaleDateDesc(createdByUserId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
