package com.example.apiinventario.sales.infrastructure.web;

import com.example.apiinventario.audit.application.AuditLogService;
import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.security.domain.port.out.AccessUserRepositoryPort;
import com.example.apiinventario.sales.domain.model.Sale;
import com.example.apiinventario.sales.domain.port.in.CreateSaleUseCase;
import com.example.apiinventario.sales.domain.port.in.GetSaleUseCase;
import com.example.apiinventario.sales.infrastructure.web.dto.*;
import com.example.apiinventario.store.domain.port.out.ProductStockPort;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/sales")
public class SaleController {

    private final CreateSaleUseCase createSaleUseCase;
    private final GetSaleUseCase getSaleUseCase;
    private final AuditLogService auditLogService;
    private final AccessUserRepositoryPort accessUserRepositoryPort;
    private final ProductStockPort productStockPort;

    public SaleController(CreateSaleUseCase createSaleUseCase,
                          GetSaleUseCase getSaleUseCase,
                          AuditLogService auditLogService,
                          AccessUserRepositoryPort accessUserRepositoryPort,
                          ProductStockPort productStockPort) {
        this.createSaleUseCase = createSaleUseCase;
        this.getSaleUseCase = getSaleUseCase;
        this.auditLogService = auditLogService;
        this.accessUserRepositoryPort = accessUserRepositoryPort;
        this.productStockPort = productStockPort;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse create(@Valid @RequestBody CreateSaleRequest request, Authentication authentication) {
        Sale sale = createSaleUseCase.create(
                request.customerName(),
                request.createdByUserId(),
                request.lines().stream().map(line -> new CreateSaleUseCase.SaleLineCommand(line.productId(), line.quantity())).toList()
        );
        auditLogService.log(authentication, "CREAR", "VENTA", sale.id(), "Venta a " + sale.customerName());
        return toResponse(sale);
    }

    @GetMapping
    public List<SaleResponse> getAll() {
        return getSaleUseCase.getAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/mine")
    public List<SaleResponse> getMine(Authentication authentication) {
        String email = authentication.getName();
        Long currentUserId = accessUserRepositoryPort.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Usuario autenticado no encontrado"))
                .id();
        return getSaleUseCase.getByCreatorUserId(currentUserId).stream().map(this::toResponse).toList();
    }

    private SaleResponse toResponse(Sale sale) {
        Set<Long> productIds = new HashSet<>();
        sale.items().forEach(item -> productIds.add(item.productId()));
        Map<Long, com.example.apiinventario.store.domain.model.Product> productsById =
                productStockPort.findProductsByIds(productIds);

        List<SaleItemResponse> items = sale.items().stream()
                .map(item -> new SaleItemResponse(
                        item.id(),
                        item.productId(),
                        productsById.get(item.productId()) != null
                                ? productsById.get(item.productId()).name()
                                : ("Producto " + item.productId()),
                        item.quantity(),
                        item.unitPrice(),
                        item.subtotal()))
                .toList();
        return new SaleResponse(sale.id(), sale.customerName(), sale.total(), sale.createdByUserId(), sale.saleDate(), items);
    }
}
