package com.example.apiinventario.store.infrastructure.web.dto;

import java.util.List;

public record FolderImageSyncResponse(
        int filesFound,
        int productsLinked,
        List<String> messages
) {
}
