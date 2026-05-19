package com.example.apiinventario.store.application;

import com.example.apiinventario.store.infrastructure.persistence.SpringDataProductRepository;
import com.example.apiinventario.store.infrastructure.persistence.entity.ProductEntity;
import com.example.apiinventario.store.infrastructure.storage.ProductImageStorage;
import com.example.apiinventario.store.infrastructure.web.dto.FolderImageSyncResponse;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Service
public class ProductFolderImageSyncService {

    private static final Pattern PRODUCT_ID_STEM = Pattern.compile("^product-(\\d+)$", Pattern.CASE_INSENSITIVE);

    private final SpringDataProductRepository productRepository;
    private final ProductImageStorage productImageStorage;

    public ProductFolderImageSyncService(SpringDataProductRepository productRepository,
                                         ProductImageStorage productImageStorage) {
        this.productRepository = productRepository;
        this.productImageStorage = productImageStorage;
    }

    public FolderImageSyncResponse syncFromFolder() {
        List<ProductEntity> products = productRepository.findAll();
        Set<Long> usedProductIds = new LinkedHashSet<>();
        for (ProductEntity p : products) {
            if (hasExistingImage(p)) {
                usedProductIds.add(p.getId());
            }
        }

        List<Path> imageFiles = collectImageFiles();
        List<String> messages = new ArrayList<>();
        int linked = 0;

        for (Path file : imageFiles) {
            String stem = fileStem(file.getFileName().toString());
            Optional<ProductEntity> match = resolveProductForStem(stem, products);
            if (match.isEmpty()) {
                messages.add("Sin producto para: " + file.getFileName());
                continue;
            }
            ProductEntity p = match.get();
            if (usedProductIds.contains(p.getId())) {
                messages.add("Omitido (ya tiene imagen): " + p.getName() + " <- " + file.getFileName());
                continue;
            }
            try {
                byte[] bytes = Files.readAllBytes(file);
                productImageStorage.store(p.getId(), bytes, p.getName());
                usedProductIds.add(p.getId());
                linked++;
                messages.add("OK: " + p.getName() + " <- " + file.getFileName());
            } catch (IOException e) {
                messages.add("Error leyendo " + file.getFileName() + ": " + e.getMessage());
            }
        }

        return new FolderImageSyncResponse(imageFiles.size(), linked, messages);
    }

    private boolean hasExistingImage(ProductEntity p) {
        boolean inDb = p.getPhoto() != null && p.getPhoto().length > 0;
        return inDb || productImageStorage.exists(p.getId(), p.getName());
    }

    private List<Path> collectImageFiles() {
        Set<Path> seen = new LinkedHashSet<>();
        List<Path> out = new ArrayList<>();
        for (Path root : productImageStorage.getReadRoots()) {
            if (!Files.isDirectory(root)) {
                continue;
            }
            try (Stream<Path> stream = Files.list(root)) {
                stream.filter(Files::isRegularFile)
                        .filter(path -> isImageFile(path.getFileName().toString()))
                        .forEach(path -> {
                            try {
                                Path abs = path.toAbsolutePath().normalize();
                                if (seen.add(abs)) {
                                    out.add(path);
                                }
                            } catch (Exception ignored) {
                                // ignorar rutas invalidas
                            }
                        });
            } catch (IOException ignored) {
                // carpeta inaccesible
            }
        }
        return out;
    }

    private static boolean isImageFile(String filename) {
        String n = filename.toLowerCase(Locale.ROOT);
        return n.endsWith(".jpg")
                || n.endsWith(".jpeg")
                || n.endsWith(".png")
                || n.endsWith(".gif")
                || n.endsWith(".webp");
    }

    private static String fileStem(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot <= 0) {
            return filename;
        }
        return filename.substring(0, dot);
    }

    private Optional<ProductEntity> resolveProductForStem(String stem, List<ProductEntity> products) {
        Matcher m = PRODUCT_ID_STEM.matcher(stem);
        if (m.matches()) {
            long id = Long.parseLong(m.group(1));
            return productRepository.findById(id);
        }
        Optional<ProductEntity> byName = matchSingleByExactName(stem, products);
        if (byName.isPresent()) {
            return byName;
        }
        return matchSingleBySlug(stem, products);
    }

    private static Optional<ProductEntity> matchSingleByExactName(String stem, List<ProductEntity> products) {
        List<ProductEntity> hits = products.stream()
                .filter(p -> p.getName() != null && p.getName().trim().equalsIgnoreCase(stem))
                .toList();
        if (hits.size() == 1) {
            return Optional.of(hits.get(0));
        }
        return Optional.empty();
    }

    private static Optional<ProductEntity> matchSingleBySlug(String stem, List<ProductEntity> products) {
        String s = stem.toLowerCase(Locale.ROOT);
        List<ProductEntity> hits = products.stream()
                .filter(p -> {
                    String slug = ProductImageStorage.slugForFilename(p.getName());
                    return slug != null && slug.equalsIgnoreCase(s);
                })
                .toList();
        if (hits.size() == 1) {
            return Optional.of(hits.get(0));
        }
        return Optional.empty();
    }
}
