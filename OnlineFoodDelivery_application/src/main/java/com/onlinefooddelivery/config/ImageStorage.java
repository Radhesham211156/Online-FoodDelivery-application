package com.onlinefooddelivery.config;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/** Saves uploaded images under a random name; the extension comes from the checked content type. */
@Component
public class ImageStorage {
    private static final Map<String, String> TYPES = Map.of("image/jpeg", ".jpg", "image/png", ".png", "image/webp", ".webp");
    private final Path dir;

    public ImageStorage(@Value("${app.upload-dir:uploads}") String dir) throws IOException {
        this.dir = Path.of(dir).toAbsolutePath();
        Files.createDirectories(this.dir);
    }
    public Path dir() { return dir; }
    public String save(MultipartFile file) throws IOException {
        String ext = TYPES.get(file.getContentType());
        if (ext == null || file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Upload a JPG, PNG or WebP image (max 2 MB)");
        String name = UUID.randomUUID() + ext;
        file.transferTo(dir.resolve(name));
        return "/uploads/" + name;
    }
}
