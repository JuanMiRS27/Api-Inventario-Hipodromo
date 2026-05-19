package com.example.apiinventario.store.application;

import com.example.apiinventario.store.infrastructure.web.dto.FolderImageSyncResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ProductFolderImageStartupRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ProductFolderImageStartupRunner.class);

    private final ProductFolderImageSyncService syncService;
    private final boolean syncOnStartup;

    public ProductFolderImageStartupRunner(
            ProductFolderImageSyncService syncService,
            @Value("${app.sync-product-images-on-startup:true}") boolean syncOnStartup) {
        this.syncService = syncService;
        this.syncOnStartup = syncOnStartup;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!syncOnStartup) {
            return;
        }
        try {
            FolderImageSyncResponse r = syncService.syncFromFolder();
            if (r.productsLinked() > 0) {
                log.info(
                        "Imagenes de productos sincronizadas al arranque: {} vinculadas de {} archivos en carpeta.",
                        r.productsLinked(),
                        r.filesFound());
            } else if (r.filesFound() > 0) {
                log.warn(
                        "Hay {} archivo(s) en la carpeta de imagenes pero ninguno se vinculo al arranque. "
                                + "Revisa nombres (igual que el producto o product-<id>) o usa en admin "
                                + "\"Sincronizar carpeta storage/product-images\". Primeros mensajes: {}",
                        r.filesFound(),
                        r.messages().stream().limit(6).toList());
            }
        } catch (Exception e) {
            log.warn("Sincronizacion de imagenes de productos al arranque omitida: {}", e.getMessage());
        }
    }
}
