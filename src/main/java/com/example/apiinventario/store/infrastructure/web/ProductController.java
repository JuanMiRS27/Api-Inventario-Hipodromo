package com.example.apiinventario.store.infrastructure.web;

import com.example.apiinventario.audit.application.AuditLogService;
import com.example.apiinventario.common.exception.BusinessException;
import com.example.apiinventario.security.domain.model.UserRole;
import com.example.apiinventario.security.infrastructure.persistence.SpringDataAccessUserRepository;
import com.example.apiinventario.security.infrastructure.persistence.entity.AccessUserEntity;
import com.example.apiinventario.store.domain.model.InventoryMovement;
import com.example.apiinventario.store.domain.model.Product;
import com.example.apiinventario.store.domain.port.in.AdjustStockUseCase;
import com.example.apiinventario.store.domain.port.in.CreateProductUseCase;
import com.example.apiinventario.store.domain.port.in.GetInventoryMovementUseCase;
import com.example.apiinventario.store.domain.port.in.GetProductUseCase;
import com.example.apiinventario.store.infrastructure.persistence.SpringDataInventoryMovementRepository;
import com.example.apiinventario.store.infrastructure.persistence.SpringDataProductRepository;
import com.example.apiinventario.store.infrastructure.persistence.entity.ProductEntity;
import com.example.apiinventario.store.infrastructure.storage.ProductImageStorage;
import com.example.apiinventario.store.infrastructure.web.dto.AdjustStockRequest;
import com.example.apiinventario.store.infrastructure.web.dto.CreateProductRequest;
import com.example.apiinventario.store.infrastructure.web.dto.InventoryMovementResponse;
import com.example.apiinventario.store.infrastructure.web.dto.ProductResponse;
import com.example.apiinventario.store.infrastructure.web.dto.UpdateProductRequest;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final GetProductUseCase getProductUseCase;
    private final AdjustStockUseCase adjustStockUseCase;
    private final GetInventoryMovementUseCase getInventoryMovementUseCase;
    private final SpringDataProductRepository productRepository;
    private final SpringDataInventoryMovementRepository movementRepository;
    private final SpringDataAccessUserRepository accessUserRepository;
    private final AuditLogService auditLogService;
    private final ProductImageStorage productImageStorage;

    public ProductController(CreateProductUseCase createProductUseCase,
                             GetProductUseCase getProductUseCase,
                             AdjustStockUseCase adjustStockUseCase,
                             GetInventoryMovementUseCase getInventoryMovementUseCase,
                             SpringDataProductRepository productRepository,
                             SpringDataInventoryMovementRepository movementRepository,
                             SpringDataAccessUserRepository accessUserRepository,
                             AuditLogService auditLogService,
                             ProductImageStorage productImageStorage) {
        this.createProductUseCase = createProductUseCase;
        this.getProductUseCase = getProductUseCase;
        this.adjustStockUseCase = adjustStockUseCase;
        this.getInventoryMovementUseCase = getInventoryMovementUseCase;
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
        this.accessUserRepository = accessUserRepository;
        this.auditLogService = auditLogService;
        this.productImageStorage = productImageStorage;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody CreateProductRequest request, Authentication authentication) {
        AccessUserEntity currentUser = getCurrentUser(authentication);
        Long createdByUserId = request.createdByUserId();
        if (currentUser.getRole() == UserRole.OPERADOR && !currentUser.getId().equals(request.createdByUserId())) {
            createdByUserId = currentUser.getId();
        }

        Product product = createProductUseCase.create(
                request.name(), request.category(), request.description(), request.unitPrice(),
                request.initialStock(), request.active(), createdByUserId
        );
        auditLogService.log(authentication, "CREAR", "PRODUCTO", product.id(), "Alta de producto " + product.name());
        return toProductResponse(product);
    }

    @GetMapping
    public List<ProductResponse> getAll() {
        return getProductUseCase.getAll().stream().map(this::toProductResponse).toList();
    }

    @PostMapping("/{productId}/stock-adjustments")
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryMovementResponse adjustStock(@PathVariable Long productId,
                                                 @Valid @RequestBody AdjustStockRequest request,
                                                 Authentication authentication) {
        InventoryMovement movement = adjustStockUseCase.adjustStock(
                productId, request.movementType(), request.quantity(), request.reason(), request.performedByUserId()
        );
        auditLogService.log(
                authentication,
                "MOV_STOCK_" + request.movementType().name(),
                "PRODUCTO",
                productId,
                "Cantidad " + request.quantity() + ". Motivo: " + request.reason()
        );
        return toMovementResponse(movement);
    }

    @GetMapping("/stock-adjustments")
    public List<InventoryMovementResponse> movements() {
        return getInventoryMovementUseCase.getAllMovements().stream().map(this::toMovementResponse).toList();
    }

    @PutMapping("/{productId}")
    @Transactional
    public ProductResponse update(@PathVariable Long productId,
                                  @Valid @RequestBody UpdateProductRequest request,
                                  Authentication authentication) {
        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("Producto no encontrado con id " + productId));
        ensureCanManageProduct(authentication, product);

        product.setName(request.name());
        product.setCategory(request.category());
        product.setDescription(request.description());
        product.setUnitPrice(request.unitPrice());
        product.setActive(request.active());
        ProductEntity saved = productRepository.save(product);
        auditLogService.log(authentication, "EDITAR", "PRODUCTO", saved.getId(), "Actualizacion de producto");
        return toProductEntityResponse(saved);
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable Long productId, Authentication authentication) {
        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("Producto no encontrado con id " + productId));
        ensureCanManageProduct(authentication, product);

        movementRepository.deleteAllByProductId(productId);
        productImageStorage.deleteIfExists(productId, product.getName());
        try {
            productRepository.delete(product);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException("No se puede eliminar el producto porque tiene ventas asociadas");
        }
        auditLogService.log(authentication, "ELIMINAR", "PRODUCTO", productId, "Eliminacion de producto");
    }

    @PostMapping("/{productId}/photo")
    @Transactional
    public ProductResponse uploadPhoto(@PathVariable Long productId,
                                       @RequestParam("file") MultipartFile file,
                                       Authentication authentication) throws Exception {
        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("Producto no encontrado con id " + productId));
        ensureCanManageProduct(authentication, product);
        if (file.isEmpty()) {
            throw new BusinessException("Debes enviar una imagen");
        }

        productImageStorage.store(productId, file.getBytes(), product.getName());
        product.setPhoto(null);
        product.setPhotoContentType(file.getContentType());
        product.setPhotoFileName(file.getOriginalFilename());
        ProductEntity saved = productRepository.save(product);
        auditLogService.log(authentication, "SUBIR_FOTO", "PRODUCTO", saved.getId(), "Carga de foto " + file.getOriginalFilename());
        return toProductEntityResponse(saved);
    }

    @GetMapping("/{productId}/photo")
    public ResponseEntity<byte[]> getPhoto(@PathVariable Long productId) {
        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("Producto no encontrado con id " + productId));
        byte[] bytes = productImageStorage.loadOrNull(productId, product.getName());
        if (bytes == null && product.getPhoto() != null && product.getPhoto().length > 0) {
            // Migracion perezosa: si estaba en DB, la copiamos a disco.
            bytes = product.getPhoto();
            productImageStorage.store(productId, bytes, product.getName());
        }
        if (bytes == null || bytes.length == 0) {
            return ResponseEntity.notFound().build();
        }
        MediaType mediaType = resolveProductPhotoMediaType(product, productId);

        String filename = product.getPhotoFileName() != null && !product.getPhotoFileName().isBlank()
                ? product.getPhotoFileName()
                : ("product-" + productId);
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(bytes);
    }

    private MediaType resolveProductPhotoMediaType(ProductEntity product, long productId) {
        String storedContentType = product.getPhotoContentType();
        if (storedContentType != null && !storedContentType.isBlank()) {
            try {
                return MediaType.parseMediaType(storedContentType);
            } catch (IllegalArgumentException ignored) {
                // continuar con detecciones alternativas
            }
        }
        String probed = productImageStorage.probeContentType(productId, product.getName());
        if (probed != null && !probed.isBlank()) {
            try {
                return MediaType.parseMediaType(probed);
            } catch (IllegalArgumentException ignored) {
                // ignorar
            }
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }

    private void ensureCanManageProduct(Authentication authentication, ProductEntity product) {
        AccessUserEntity currentUser = getCurrentUser(authentication);
        if (currentUser.getRole() == UserRole.OPERADOR && !currentUser.getId().equals(product.getCreatedBy().getId())) {
            throw new BusinessException("No tienes permisos para modificar o eliminar este producto");
        }
    }

    private AccessUserEntity getCurrentUser(Authentication authentication) {
        return accessUserRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new BusinessException("Usuario autenticado no encontrado"));
    }

    private ProductResponse toProductResponse(Product product) {
        return new ProductResponse(
                product.id(),
                product.name(),
                product.category(),
                product.description(),
                product.unitPrice(),
                product.stock(),
                product.active(),
                product.hasPhoto(),
                "/api/v1/products/" + product.id() + "/photo",
                product.createdByUserId(),
                product.createdAt()
        );
    }

    private ProductResponse toProductEntityResponse(ProductEntity product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getDescription(),
                product.getUnitPrice(),
                product.getStock(),
                product.isActive(),
                (product.getPhoto() != null && product.getPhoto().length > 0)
                        || productImageStorage.exists(product.getId(), product.getName()),
                "/api/v1/products/" + product.getId() + "/photo",
                product.getCreatedBy().getId(),
                product.getCreatedAt()
        );
    }

    private InventoryMovementResponse toMovementResponse(InventoryMovement movement) {
        return new InventoryMovementResponse(
                movement.id(),
                movement.productId(),
                movement.movementType(),
                movement.quantity(),
                movement.reason(),
                movement.performedByUserId(),
                movement.movementDate()
        );
    }
}
