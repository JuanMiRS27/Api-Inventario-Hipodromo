package com.example.apiinventario.store.infrastructure.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

@Component
public class ProductImageStorage {

    private static final Logger log = LoggerFactory.getLogger(ProductImageStorage.class);

    /** Carpeta donde se escriben las nuevas imagenes (config / user.dir). */
    private final Path writeRoot;
    /** Rutas donde se buscan archivos ya existentes (evita confusion por carpetas anidadas). */
    private final List<Path> readRoots;

    public ProductImageStorage(@Value("${app.product-images-dir}") String dir) {
        Path configured = Path.of(dir);
        Path cwd = Path.of(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
        this.writeRoot = (configured.isAbsolute() ? configured : cwd.resolve(configured)).normalize();

        LinkedHashSet<Path> roots = new LinkedHashSet<>();
        roots.add(writeRoot);
        roots.add(cwd.resolve("storage").resolve("product-images").normalize());
        roots.add(cwd.resolve("ApiInventario-main").resolve("storage").resolve("product-images").normalize());
        Path parent = cwd.getParent();
        if (parent != null) {
            roots.add(parent.resolve("ApiInventario-main").resolve("storage").resolve("product-images").normalize());
        }
        this.readRoots = new ArrayList<>(roots);

        try {
            Files.createDirectories(writeRoot);
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "No se pudo crear la carpeta de imagenes de productos: " + writeRoot, e);
        }
        log.info(
                "Imagenes de productos: escritura en [{}]. Busqueda de archivos en: {}. "
                        + "Nombres aceptados: product-<id>, <nombre producto>.jpg o slug (ej. jabon-equino.jpg).",
                writeRoot,
                readRoots);
    }

    private String fileBase(long productId) {
        return "product-" + productId;
    }

    private Path canonicalInRoot(Path root, long productId) {
        return root.resolve(fileBase(productId));
    }

    /**
     * Archivo principal sin extension ({@code product-3}) o con extension ({@code product-3.jpg}).
     */
    private Optional<Path> resolvePathInDirectory(Path directory, long productId) {
        try {
            if (!Files.isDirectory(directory)) {
                return Optional.empty();
            }
            Path exact = canonicalInRoot(directory, productId);
            if (Files.isRegularFile(exact)) {
                return Optional.of(exact);
            }
            String base = fileBase(productId).toLowerCase(Locale.ROOT);
            try (Stream<Path> stream = Files.list(directory)) {
                return stream
                        .filter(Files::isRegularFile)
                        .filter(p -> matchesProductIdFile(base, p.getFileName().toString()))
                        .min(Comparator.comparing(p -> p.getFileName().toString().toLowerCase(Locale.ROOT)));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo listar imagenes en " + directory, e);
        }
    }

    private static boolean matchesProductIdFile(String baseLower, String fileName) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        return lower.equals(baseLower) || lower.startsWith(baseLower + ".");
    }

    private static String fileStem(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot <= 0) {
            return filename;
        }
        return filename.substring(0, dot);
    }

    /**
     * Nombre de archivo estable a partir del nombre del producto (minusculas, sin acentos, guiones).
     */
    public static String slugForFilename(String productName) {
        if (productName == null) {
            return null;
        }
        String trimmed = productName.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        String normalized = Normalizer.normalize(trimmed, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        String slug = normalized.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (slug.isEmpty()) {
            return null;
        }
        return slug.length() > 120 ? slug.substring(0, 120) : slug;
    }

    private Optional<Path> resolveByExactProductName(Path directory, String productNameTrimmed) {
        try {
            if (!Files.isDirectory(directory)) {
                return Optional.empty();
            }
            try (Stream<Path> stream = Files.list(directory)) {
                return stream
                        .filter(Files::isRegularFile)
                        .filter(p -> fileStem(p.getFileName().toString()).equalsIgnoreCase(productNameTrimmed))
                        .min(Comparator.comparing(p -> p.getFileName().toString().toLowerCase(Locale.ROOT)));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo listar imagenes en " + directory, e);
        }
    }

    private Optional<Path> resolveBySlug(Path directory, String slug) {
        if (slug == null || slug.isBlank()) {
            return Optional.empty();
        }
        String slugLower = slug.toLowerCase(Locale.ROOT);
        try {
            if (!Files.isDirectory(directory)) {
                return Optional.empty();
            }
            try (Stream<Path> stream = Files.list(directory)) {
                return stream
                        .filter(Files::isRegularFile)
                        .filter(p -> {
                            String fn = p.getFileName().toString().toLowerCase(Locale.ROOT);
                            return fn.equals(slugLower) || fn.startsWith(slugLower + ".");
                        })
                        .min(Comparator.comparing(p -> p.getFileName().toString().toLowerCase(Locale.ROOT)));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo listar imagenes en " + directory, e);
        }
    }

    private Optional<Path> resolvePath(long productId, String productName) {
        for (Path root : readRoots) {
            Optional<Path> byId = resolvePathInDirectory(root, productId);
            if (byId.isPresent()) {
                return byId;
            }
        }
        if (productName != null) {
            String trimmed = productName.trim();
            if (!trimmed.isEmpty()) {
                for (Path root : readRoots) {
                    Optional<Path> byName = resolveByExactProductName(root, trimmed);
                    if (byName.isPresent()) {
                        return byName;
                    }
                }
                String slug = slugForFilename(trimmed);
                if (slug != null) {
                    for (Path root : readRoots) {
                        Optional<Path> bySlug = resolveBySlug(root, slug);
                        if (bySlug.isPresent()) {
                            return bySlug;
                        }
                    }
                }
            }
        }
        return Optional.empty();
    }

    public void store(long productId, byte[] data, String productName) {
        deleteAllForProduct(productId, productName);
        try {
            Files.write(canonicalInRoot(writeRoot, productId), data);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar la imagen del producto " + productId, e);
        }
    }

    public byte[] loadOrNull(long productId, String productName) {
        Optional<Path> resolved = resolvePath(productId, productName);
        if (resolved.isEmpty()) {
            return null;
        }
        try {
            return Files.readAllBytes(resolved.get());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer la imagen del producto " + productId, e);
        }
    }

    public boolean exists(long productId, String productName) {
        return resolvePath(productId, productName).isPresent();
    }

    public String probeContentType(long productId, String productName) {
        Optional<Path> resolved = resolvePath(productId, productName);
        if (resolved.isEmpty()) {
            return null;
        }
        Path path = resolved.get();
        try {
            String probed = Files.probeContentType(path);
            if (probed != null && !probed.isBlank()) {
                return probed;
            }
        } catch (IOException ignored) {
            // continuar por extension
        }
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".png")) {
            return "image/png";
        }
        if (name.endsWith(".gif")) {
            return "image/gif";
        }
        if (name.endsWith(".webp")) {
            return "image/webp";
        }
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        return null;
    }

    public void deleteIfExists(long productId, String productName) {
        deleteAllForProduct(productId, productName);
    }

    private void deleteAllForProduct(long productId, String productName) {
        for (Path root : readRoots) {
            deleteProductIdFilesInDirectory(root, productId);
            deleteNameBasedFilesInDirectory(root, productName);
        }
    }

    private void deleteProductIdFilesInDirectory(Path directory, long productId) {
        try {
            Files.deleteIfExists(canonicalInRoot(directory, productId));
            if (!Files.isDirectory(directory)) {
                return;
            }
            String base = fileBase(productId).toLowerCase(Locale.ROOT);
            try (Stream<Path> stream = Files.list(directory)) {
                stream
                        .filter(Files::isRegularFile)
                        .filter(p -> matchesProductIdFile(base, p.getFileName().toString()))
                        .forEach(p -> {
                            try {
                                Files.deleteIfExists(p);
                            } catch (IOException e) {
                                throw new UncheckedIOException(
                                        "No se pudo borrar la imagen " + p.getFileName(), e);
                            }
                        });
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo borrar imagenes del producto " + productId, e);
        }
    }

    public Path getWriteRoot() {
        return writeRoot;
    }

    public List<Path> getReadRoots() {
        return List.copyOf(readRoots);
    }

    private void deleteNameBasedFilesInDirectory(Path directory, String productName) {
        if (productName == null) {
            return;
        }
        String trimmed = productName.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        try {
            if (!Files.isDirectory(directory)) {
                return;
            }
            String slug = slugForFilename(trimmed);
            String slugLower = slug != null ? slug.toLowerCase(Locale.ROOT) : null;
            try (Stream<Path> stream = Files.list(directory)) {
                stream.filter(Files::isRegularFile).forEach(p -> {
                    String fn = p.getFileName().toString();
                    String stem = fileStem(fn);
                    String fnLower = fn.toLowerCase(Locale.ROOT);
                    boolean matchExact = stem.equalsIgnoreCase(trimmed);
                    boolean matchSlug = slugLower != null
                            && (fnLower.equals(slugLower) || fnLower.startsWith(slugLower + "."));
                    if (matchExact || matchSlug) {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException e) {
                            throw new UncheckedIOException("No se pudo borrar " + p.getFileName(), e);
                        }
                    }
                });
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo borrar imagenes por nombre en " + directory, e);
        }
    }
}
