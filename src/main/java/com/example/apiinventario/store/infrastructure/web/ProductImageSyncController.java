package com.example.apiinventario.store.infrastructure.web;

import com.example.apiinventario.store.application.ProductFolderImageSyncService;
import com.example.apiinventario.store.infrastructure.web.dto.FolderImageSyncResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/product-images")
public class ProductImageSyncController {

    private final ProductFolderImageSyncService folderImageSyncService;

    public ProductImageSyncController(ProductFolderImageSyncService folderImageSyncService) {
        this.folderImageSyncService = folderImageSyncService;
    }

    @PostMapping("/sync-from-folder")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERADOR')")
    public FolderImageSyncResponse syncFromFolder() {
        return folderImageSyncService.syncFromFolder();
    }
}
