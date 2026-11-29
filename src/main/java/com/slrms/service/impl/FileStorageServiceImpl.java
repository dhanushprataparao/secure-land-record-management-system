package com.slrms.service.impl;

import com.slrms.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final Path rootLocation;
    private final List<String> allowedTypes;
    private final long maxFileSize;

    public FileStorageServiceImpl(
            @Value("${app.upload.dir:./uploads/documents}") String uploadDir,
            @Value("${app.upload.allowed-types:application/pdf,image/jpeg,image/png}") String allowedTypesStr,
            @Value("${app.upload.max-size:10485760}") long maxFileSize) {
        this.rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.allowedTypes = Arrays.asList(allowedTypesStr.split(","));
        this.maxFileSize = maxFileSize;

        try {
            Files.createDirectories(this.rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize document storage folder at: " + this.rootLocation, e);
        }
    }

    @Override
    public StoredFile store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Cannot store an empty file.");
        }

        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("File size (" + file.getSize() + " bytes) exceeds maximum permitted limit (" + maxFileSize + " bytes).");
        }

        String contentType = file.getContentType();
        if (contentType == null || !isContentTypeAllowed(contentType)) {
            throw new IllegalArgumentException("Invalid file type '" + contentType + "'. Allowed types: PDF, JPEG, PNG.");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) originalFilename = "document";
        // Clean original filename to prevent path traversal
        originalFilename = Paths.get(originalFilename).getFileName().toString();

        String extension = getFileExtension(originalFilename);
        if (!isExtensionAllowed(extension)) {
            throw new IllegalArgumentException("File extension ." + extension + " is not permitted.");
        }

        // Generate secure server-side random filename
        String storedFilename = UUID.randomUUID() + (extension.isEmpty() ? "" : "." + extension);
        Path destinationFile = this.rootLocation.resolve(storedFilename).normalize().toAbsolutePath();

        // Path traversal defense check
        if (!destinationFile.getParent().equals(this.rootLocation.toAbsolutePath())) {
            throw new SecurityException("Cannot store file outside current directory: " + storedFilename);
        }

        // Compute SHA-256 hash while saving
        String sha256Hash;
        try (InputStream inputStream = file.getInputStream()) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int read;
            try (var outputStream = Files.newOutputStream(destinationFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
                while ((read = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, read);
                    digest.update(buffer, 0, read);
                }
            }
            sha256Hash = HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException e) {
            sha256Hash = null;
        }

        return new StoredFile(originalFilename, storedFilename, contentType, file.getSize(), sha256Hash);
    }

    @Override
    public Resource loadAsResource(String fileName) throws IOException {
        try {
            Path file = rootLocation.resolve(fileName).normalize();
            // Security: Path traversal prevention
            if (!file.toAbsolutePath().startsWith(rootLocation.toAbsolutePath())) {
                throw new SecurityException("Unauthorized file access path traversal attempt.");
            }
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new NoSuchFileException("Could not read file: " + fileName);
            }
        } catch (MalformedURLException e) {
            throw new NoSuchFileException("Malformed file path: " + fileName);
        }
    }

    @Override
    public void delete(String fileName) throws IOException {
        Path file = rootLocation.resolve(fileName).normalize();
        if (!file.toAbsolutePath().startsWith(rootLocation.toAbsolutePath())) {
            throw new SecurityException("Unauthorized file deletion path traversal attempt.");
        }
        Files.deleteIfExists(file);
    }

    @Override
    public Path getStorageLocation() {
        return rootLocation;
    }

    private boolean isContentTypeAllowed(String contentType) {
        String cleanType = contentType.toLowerCase().trim();
        return allowedTypes.stream().anyMatch(type -> type.trim().equalsIgnoreCase(cleanType));
    }

    private boolean isExtensionAllowed(String extension) {
        String ext = extension.toLowerCase().trim();
        return List.of("pdf", "jpg", "jpeg", "png").contains(ext);
    }

    private String getFileExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < filename.length() - 1) {
            return filename.substring(dotIndex + 1);
        }
        return "";
    }
}
